package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileStorageService {
    public Resource load(String type, String id) throws MalformedURLException, FileNotFoundException {
    	String safeId = Paths.get(id).getFileName().toString();
    	Path destination = Paths.get("files", type, safeId);
    	if (Files.exists(destination)) {
    		return new UrlResource(destination.toUri());
    	}
    	throw new FileNotFoundException();
    }
	
    public String extensionFromFilename(String filename) {
    	String[] parts = filename.split("\\.");
		return parts[parts.length - 1];
    }
    
	public boolean store(String type, String id, MultipartFile file) {
		String safeId = Paths.get(id).getFileName().toString();
		Path destination = Paths.get("files", type, safeId);
		try (InputStream inputStream = file.getInputStream()) {
			Files.copy(inputStream, destination, StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			return false;
		}
		return true;
	}
	
	// Returns the new name, or null if bad
	public String storeWithRandomName(String type, MultipartFile file) {
		if (file == null || file.isEmpty()) {
			return null;
		}
		String originalFilename = file.getOriginalFilename();
		if (originalFilename == null || originalFilename.isBlank()) {
			return null;
		}
		String newFileName;
		String extension = extensionFromFilename(originalFilename);
		if (extension.isBlank()) {
			return null;
		}
		do {
			newFileName = UUID.randomUUID() + "." + extension;			
		} while (Files.exists(Paths.get("files", type, newFileName)));
		
		if (store(type, newFileName, file)) {
			return newFileName;
		} else {
			return null;
		}
	}
	
	public boolean delete(String type, String id) {
    	String safeId = Paths.get(id).getFileName().toString();
    	Path destination = Paths.get("files", type, safeId);
    	try {
			Files.delete(destination);
		} catch (IOException e) {
			return false;
		}
    	return true;
	}
}