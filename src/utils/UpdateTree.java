package utils;
import java.util.ArrayList;
public class UpdateTree{
	General gen = new General();

	public UpdateTree(){
		updateFiles();
		new TreeCreation();
	}

	public void updateFiles(){
		String[] lines = gen.readFileLinesToList(".jGit/.addedFiles");

		ArrayList<String> files = new ArrayList<>();

		for (String line : lines){
			if (line.isBlank()){
				continue;
			}

			String fileName = line.substring(0, line.lastIndexOf(" "));

			files.add(fileName);
		}

		files.add(0, "add");

		new AddFile(files.toArray(new String[0]));
	}
}