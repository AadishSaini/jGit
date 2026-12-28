package utils;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;
import java.io.IOException;

public class General {

    // create a folder on the given *path*
    public void createDir(String path) throws IOException{
        Path folderPath = Paths.get(path);
        Files.createDirectories(folderPath);
        System.out.println("[LOG : Created the directory: " + folderPath + "]");
        
    }
    // create a file on the given *path*
    public void createFile(String path) throws IOException{
        Path filePath = Paths.get(path);
        Files.createFile(filePath);
        System.out.println("[LOG : Created the file: " + filePath + "]");
    }

    // create init files and directory on the call of argument *init*
    public void createInitFilesAndFolders() {
        try {
            createDir(".jGit");
            createDir(".jGit/objects");
            createDir(".jGit/ref");
            createFile(".jGit/ref/head");
            createFile(".jGit/.jGitignore");
            createFile(".jGit/.addedFiles");
            createFile(".jGit/.branchInfo");
        } 
        catch (IOException e) {
            System.err.println("jGit initialization failed: " + e.getMessage());
        }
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
