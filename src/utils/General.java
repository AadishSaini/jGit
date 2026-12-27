package utils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

public class General {

    // create a folder on the given *path*
    public void createDir(String path) {
        Path folderPath = Paths.get(path);

        try{
            Files.createDirectories(folderPath);
            System.out.println("[LOG : Created the directory: " + folderPath + "]");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        
    }
    // create a file on the given *path*
    public void createFile(String path){
        Path filePath = Paths.get(path);

        try {
            Files.createFile(filePath);
            System.out.println("[LOG : Created the file: " + filePath + "]");
        } catch (IOException e) {
            throw new RuntimeException(e);    
        }
    }

    // create init files and directory on the call of argument *init*
    public void createInitFilesAndFolders() {
        createDir(".jGit");
        createDir(".jGit/objects");
        createFile(".jGit/.jGitignore");
        createFile(".jGit/.addedFiles");
        createFile(".jGit/.branchInfo");
    }


    
    

    public void writeInfileAppend(String path, String content) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path, true))) {
            writer.write(content);
            writer.newLine();
        } catch (IOException e) {
            System.err.println("An error occurred: " + e.getMessage());
        }
    }

    public String readInfile(String path) {
        String content = "";
        try (BufferedReader reader = Files.newBufferedReader(Path.of(path), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                content += line;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return content;
    }

    public static String[] readFileLinesToList(String path) {
        String[] linesFinal = new String[0];
        try (Stream<String> lines = Files.lines(Paths.get(path))) {
            linesFinal = lines.toArray(String[]::new);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return linesFinal;
    }

}
