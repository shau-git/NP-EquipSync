package NP_FYP.EquipSync.cloudinary;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {
    private final Cloudinary cloudinary;

    public String uploadImage(MultipartFile file) {
        try {
            Map<?, ?> uploadResult = this.cloudinary.uploader().upload(file.getBytes(), Map.of());
            return (String) uploadResult.get("secure_url");
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image to Cloudinary", e);
        }
    }


    // Deletes an existing Cloudinary asset using its URL
    public void deleteImageByUrl(String imageUrl) {
        try {
            // Parses public_id from secure URL string
            String publicId = extractPublicIdFromUrl(imageUrl);

            // Checks if public_id extraction failed
            if (publicId == null || publicId.isBlank()) {
                throw new IllegalArgumentException("Could not extract public ID from the provided URL.");
            }

            // Deletes the asset using its public_id
            Map<?, ?> result = cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());

            // Cloudinary returns {"result": "ok"} if successful
            // Checks is Cloudinary response status is not "ok"
            if(!"ok".equals(result.get("result"))) {
                // Throws exception if Cloudinary deletion failed
                throw new RuntimeException("Error updating image from Cloudinary: " + result.get("result"));
            }
        } catch (IOException e) {
            throw new RuntimeException("Error updating image from Cloudinary!", e);
        }
    }



    // Helper method to parse the public_id from a Cloudinary secure URL
    private String extractPublicIdFromUrl(String url) {
        if (url == null || url.isBlank()) { // Checks for null or empty input URL
            return null; // Returns null immediately for invalid input
        } // Closes null check

        try {
            int uploadIndex = url.indexOf("/upload/"); // get the start index of "/upload/"
            if (uploadIndex == -1) return null;

            // Get everything after "/upload/"
            String afterUpload = url.substring(uploadIndex + 8);

            // Strip version prefix if present (e.g., "v12345678/")
            if (afterUpload.matches("^v\\d+/.+")) {
                afterUpload = afterUpload.substring(afterUpload.indexOf("/") + 1);
            }

            // Finds last dot position preceding file extension
            // Remove the file extension (e.g., ".jpg", ".png")
            int lastDotIndex = afterUpload.lastIndexOf(".");

            // Checks if file extension exists
            if (lastDotIndex != -1) {
                // Strips file extension from public_id
                afterUpload = afterUpload.substring(0, lastDotIndex);
            }

            return afterUpload; // Returns something like "folder/sample" or just "sample"
        } catch (Exception e) {
            return null;
        }
    }
}
