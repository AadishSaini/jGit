package utils;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;
import java.util.Comparator;

public class TreeCreation {
    General gen = new General();
    private String rootHash;

    public TreeCreation() {
        String[] files = getFiles();

        TreeNode root = new TreeNode("ROOT", "", false); // (NAME, HASH, isFile)
        TreeNode curr = root;

        for (String file : files) {
            // src/c.txt -> [src, c.txt]
            String[] folderOrFiles = file.split("/");

            for (int i = 1; i <= folderOrFiles.length; i++) {
                String folderOrFile = folderOrFiles[i-1];
                // the file/folder already exists
                if (curr.children.containsKey(folderOrFile)) {
                    curr = curr.children.get(folderOrFile);
                }
                // the file/folder does not exist
                else {
                    // the given "folderOrFiles[i]" is the file (isFile = True)
                    if (i == folderOrFiles.length) {
                        String[] nameAndHash = folderOrFile.split(" ");
                        TreeNode newFileNode = new TreeNode(nameAndHash[0], nameAndHash[1], true);
                        curr.children.put(nameAndHash[0], newFileNode);
                        break;
                    }
                    // the given "folderOrFile[i]" is a folder (isFile = False)
                    else {
                        TreeNode newDirectoryNode = new TreeNode(folderOrFile, "", false);
                        curr.children.put(folderOrFile, newDirectoryNode);
                        curr = curr.children.get(folderOrFile);
                    }
                }
            }
            curr = root;
        }

        CreateDirHashesFromTrees(root);
        
        System.out.println();
        this.rootHash = root.hash;
        printTree(root);

    }

    public String getRootHash(){
        return rootHash;
    }

    public void getDirHashAndStore(TreeNode node, List<TreeNode> files){
        String textToConvert = "";

        files.sort(Comparator.comparing(child -> child.name));
        for (TreeNode fileNode: files){
            if (fileNode.isFile){
                textToConvert+="blob ";
            } else{
                textToConvert+="tree "; 
            }
            textToConvert+= fileNode.hash;
            textToConvert+= " ";
            textToConvert+= fileNode.name;
            textToConvert+= "\n";
        }
        System.out.println(textToConvert);
        String hashVal = ToSHA1.SHA1(
            "tree "+ textToConvert.length()+"\0"+textToConvert
        );

        node.hash = hashVal;


        String treeObjDir = ".jGit/objects/"+hashVal.substring(0, 2);
        String treeObjFilePath =  treeObjDir + "/" + hashVal.substring(2);
        
        // create the file and add content in the blob file
        if (!Files.exists(Paths.get(treeObjFilePath))){
            try {
                gen.createDir(treeObjDir);
            } catch (IOException e){
                throw new RuntimeException(e);
            }
            try {
                Files.writeString(
                    Paths.get(treeObjFilePath),
                    "tree " + textToConvert.length() + "\0" + textToConvert
                );
            }
            catch (IOException e){
                throw new RuntimeException(e);
            }
        }

    }

    public void CreateDirHashesFromTrees(TreeNode root){
        TreeNode curr = root;
        if(curr.isFile){
            return;
        }

        // format of a dir hash:- 
        // blob hashX fileName
        // tree hashX folderName

        // find the lowest dir 
        // collect the hashes of files below it
        // assign it the hash 
        // create tree in the .jGit/objects
        // assign it the hash in the tree
        // repeat

        List<TreeNode> children = new ArrayList<>();
        for (TreeNode child : curr.children.values()){
            CreateDirHashesFromTrees(child);
            children.add(child);
        }
        getDirHashAndStore(curr, children);
    }

    // returns all the files in the .addedFiles
    public String[] getFiles() {
        String[] lines = gen.readFileLinesToList(".jGit/.addedFiles");
        String[] files = new String[lines.length];

        int i = 0;
        for (String line : lines) {
            files[i] = line;
            i++;
        }

        return files;
    }
    
    // easy call 
    public void printTree(TreeNode node) {
        printTree(node, "", true);
    }

    // print the tree formed from the root
    private void printTree(TreeNode node, String prefix, boolean isLast) {
        String type = node.isFile ? "FILE" : "DIR";

        System.out.println(
                prefix +
                        (isLast ? "└── " : "├── ") +
                        node.name +
                        " [" + type + "]" +
                        " hash=" + node.hash
        );

        int size = node.children.size();
        int i = 0;

        for (TreeNode child : node.children.values()) {
            i++;

            String childPrefix =
                    prefix + (isLast ? "    " : "│   ");

            printTree(child, childPrefix, i == size);
        }
    }

    
}
