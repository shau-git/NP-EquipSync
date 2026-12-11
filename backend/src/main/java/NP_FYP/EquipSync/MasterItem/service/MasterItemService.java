package NP_FYP.EquipSync.MasterItem.service;

import NP_FYP.EquipSync.MasterItem.DTO.MasterItemActionResponseDTO;
import NP_FYP.EquipSync.MasterItem.DTO.MasterItemRequestDTO;
import NP_FYP.EquipSync.MasterItem.DTO.MasterItemResponseDTO;
import NP_FYP.EquipSync.MasterItem.MasterItem;
import NP_FYP.EquipSync.MasterItem.mapper.MasterItemMapper;
import NP_FYP.EquipSync.MasterItem.repo.MasterItemRepository;
import NP_FYP.EquipSync.cloudinary.CloudinaryService;
import NP_FYP.EquipSync.common.exception.BusinessException;
import NP_FYP.EquipSync.common.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MasterItemService {

    private final MasterItemMapper masterItemMapper;
    private final MasterItemRepository masterItemRepo;
    private final CloudinaryService cloudinaryService;


    // get All Master Item
    public List<MasterItemResponseDTO> findAll() {
        List<MasterItem> masterItems =  this.masterItemRepo.findAll();
        return masterItems.stream()
                .map(this.masterItemMapper::from_MasterItem_to_MasterItemResponseDTO)
                .collect(Collectors.toList());
    }



    // Creates a new MasterItem with optional image upload
    @Transactional
    public MasterItemActionResponseDTO createMasterItem(
            MasterItemRequestDTO masterItemRequestDTO,
            MultipartFile file
    ) {

        // Trims and uppercases item code
        String normalizedCode = MasterItemMapper.normalizeCode(masterItemRequestDTO.code());
        // Rejects duplicate codes across all existing items
        this.validateUniqueItemCode(normalizedCode, null);

        // Defaults image URL to null when no file is provided
        String imageUrl = null;
        // Checks whether a non-empty file was uploaded
        if (file != null && !file.isEmpty()) {
            // Validates and uploads image to Cloudinary
            imageUrl = this.replaceOrUploadImage(file, null);
        }

        // Builds new entity
        MasterItem newMasterItem = this.masterItemMapper.from_MasterItemRequestDTO_to_MasterItem(
                masterItemRequestDTO,
                imageUrl   // Passes uploaded Cloudinary URL (or null)
        );

        // Persists the new MasterItem in DB
        MasterItem savedItem = masterItemRepo.save(newMasterItem);

        return this.masterItemMapper.toMasterItemActionResponseDTO(savedItem, "New master item created");
    }


    // Updates an existing MasterItem and optionally replaces its image
    @Transactional
    public MasterItemActionResponseDTO updateMasterItem(
            Long item_id,
            MasterItemRequestDTO masterItemRequestDTO,
            MultipartFile file
    ) {
        // Loads existing item or throws ITEM_NOT_FOUND
        MasterItem targetedItem = this.findByItemId(item_id);

        // Normalizes requested code
        String normalizedCode = MasterItemMapper.normalizeCode(masterItemRequestDTO.code());
        // Ensures no other item (id != item_id) uses this code
        this.validateUniqueItemCode(normalizedCode, item_id);

        // Preserves existing image URL by default
        String imageUrl = targetedItem.getImage();
        // Checks if a replacement image file was sent
        if (file != null && !file.isEmpty()) {
            // Uploads new image and deletes old one
            imageUrl = this.replaceOrUploadImage(file, targetedItem.getImage());
        }

        // Updates fields in place
        this.masterItemMapper.updateEntityFromDTO(targetedItem, masterItemRequestDTO, imageUrl);
        // Saves updated entity in DB
        MasterItem updatedMasterItem = this.masterItemRepo.save(targetedItem);

        return this.masterItemMapper.toMasterItemActionResponseDTO(updatedMasterItem, "Master item updated");
    }


    // Deletes a MasterItem and its associated Cloudinary image
    @Transactional
    public Map<String, String> deleteMasterItem(Long item_id) {
        // Finds target item or throws ITEM_NOT_FOUND
        MasterItem targetItem = this.findByItemId(item_id);

        // Checks if item has a stored image URL
        if(targetItem.getImage() != null  && !targetItem.getImage().isBlank()) {
            // Deletes image from Cloudinary
            this.cloudinaryService.deleteImageByUrl(targetItem.getImage());
        }
        // Deletes the MasterItem record from the database
        this.masterItemRepo.deleteById(item_id);

        // Returns confirmation response map
        return Map.of("message", "Master Item deleted successfully.");
    }


    // Validates, uploads, and optionally deletes old image
    private String replaceOrUploadImage(MultipartFile file, String oldImageUrl) {
        // Reads MIME content type of uploaded file
        String contentType = file.getContentType();
        // Rejects non-image MIME types
        if (contentType == null || !contentType.startsWith("image/")) {
            // Throws validation error for invalid file type
            throw new IllegalArgumentException("Only image files are allowed");
        }

        // Uploads new image first to avoid losing existing image on failure
        String uploadedUrl = this.cloudinaryService.uploadImage(file);

        // Checks if there is a previous image to remove
        if (oldImageUrl != null && !oldImageUrl.isBlank()) {
            // delete old image in Cloudinary if needed
            this.cloudinaryService.deleteImageByUrl(oldImageUrl);
        }

        // Returns the secure URL of the newly uploaded image
        return uploadedUrl;
    }


    // Helper to fetch MasterItem by ID or throw domain exception
    private MasterItem findByItemId(Long item_id) {
        return this.masterItemRepo.findByItemId(item_id)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.ITEM_NOT_FOUND,item_id));
    }



    // Validates code uniqueness for POST or PUT
    private void validateUniqueItemCode(String normalizedCode, Long excludeId) {
        // Skips blank check here (handled by @NotBlank)
        if (normalizedCode == null || normalizedCode.isBlank()) {
            return;
        }

        // Checks creation mode when excludeId is null
        boolean codeExists = (excludeId == null)
                // Checks all rows for case-insensitive match
                ? this.masterItemRepo.existsByCodeIgnoreCase(normalizedCode)
                // Ignores current item on update
                : this.masterItemRepo.existsByCodeIgnoreCaseAndItemIdNot(normalizedCode, excludeId);

        // Triggers exception if a duplicate code already exists
        if (codeExists) {
            // Throws duplicate code error
            throw new BusinessException(ErrorCode.ITEM_CODE_EXISTS, normalizedCode);
        }
    }
}
