package utils;
import java.io.IOException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.*;

public class Commit{
	General gen = new General();
	public Commit(){
		String treeHash = new TreeCreation().getRootHash();
		System.out.println(treeHash);

		List<String> metadata = getMetaData();


		String content = "tree "+treeHash+"\n"+"Author: "+metadata.get(0)+"\n"+"Timestamp: "+metadata.get(1) + "\n" + metadata.get(2);
		String contentToHash = "commit " + content.length() + "\0"+content;
		String hashed = ToSHA1.SHA1(contentToHash);


        String commitFileDir = ".jGit/objects/"+hashed.substring(0, 2);
        String commitFilePath =  commitFileDir + "/" + hashed.substring(2);

        if (!Files.exists(Paths.get(commitFilePath))){
            try{
                gen.createDir(commitFileDir);
            } catch (IOException e){ throw new RuntimeException(e);}
            try {
                Files.writeString(
                    Paths.get(commitFilePath),
                    "commit " + content.length() + "\0" + content 
                );
            }
            catch (IOException e){
                throw new RuntimeException(e);
            }
        }

		// try {
		// 	gen.createFile(commitHashPath);
		// } catch (IOException e){
		// 	throw new RuntimeException(e);
		// }

        try{
			Files.writeString(Paths.get(".jGit/ref/head/main"), hashed);
		} catch (IOException e){
			throw new RuntimeException(e);
		}
	}


	public List<String> getMetaData(){
		// List<String> metadata = new ArrayList<>();
		// LocalTime currentTime = LocalTime.now();

		// metadata.add("Aadish Saini");
		// metadata.add(currentTime);
		return List.of("Aadish Saini", LocalTime.now().toString(), "commit message");
	}
}