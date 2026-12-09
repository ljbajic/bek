package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Service;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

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