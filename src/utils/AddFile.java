package utils;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.nio.file.Paths;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;

// TODO: L56 and ignoreFiles ignore
public class AddFile {
    // get the arary of files which are appended to the arguements
    General gen=new General();
        
    public AddFile(String[] completeInstructionSet){
        String[] sliced = Arrays.copyOfRange(completeInstructionSet, 1, completeInstructionSet.length);

        ArrayList<String> slicedFinal = new ArrayList<>();

        for (String s : sliced) {
            if (Objects.equals(s, "&&")) {
                break;
            }
            slicedFinal.add(s);
        }
        System.out.println(slicedFinal);
        this.addFiles(slicedFinal);

    }

    public void addFiles(ArrayList<String> sliced){
        String fileContent;
        for (String s : sliced) {
            if (isFileAlreadyAdded(s)){                 // remove then TODO implimented
                continue;
            }

            // get content of the file
            fileContent = gen.readInfile(s);
            System.out.println("AddFile called and read the content of file "+ s+ "!: \""+fileContent+"\"");

            // create hash of the file
            String hashValue = createSha1(fileContent);
            System.out.println("Created the hash for the file "+ s+ "!: \""+hashValue+"\"");

            // strings for blob file dir and file 
            String blobFileDir = ".jGit/objects/"+hashValue.substring(0, 2);
            String blobFilePath =  blobFileDir + "/" + hashValue.substring(2);
            
            // create the file and add content in the blob file
            if (!Files.exists(Paths.get(blobFilePath))){
                try{
                    gen.createDir(blobFileDir);
                } catch (IOException e){ throw new RuntimeException(e);}
                try {
                    Files.writeString(
                        Paths.get(blobFilePath),
                        "blob " + fileContent.length() + "\0" + fileContent
                    );
                }
                catch (IOException e){
                    throw new RuntimeException(e);
                }
            }

            // adding the file with their hash in the .appendedFiles                 TODO: impliment maps for only one entry per file to resolve duplicate entries for the same file
            gen.writeInfileAppend(".jGit/.addedFiles", s+" "+hashValue);
        }
    }

    // returns the sha1 in the format of hash(blob INT_SIZE\0FILE_CONTENT)
    public String createSha1(String fileContent) {
        return ToSHA1.SHA1(
                "blob " + Integer.toString(fileContent.length())+"\0"+fileContent
        );
    }

    // check existence of file in .addedFiles
    public boolean isFileAlreadyAdded(String fileName) {
        String addedFiles = gen.readInfile(".jGit/.addedFiles");

        return addedFiles.contains(fileName);
    }
}
