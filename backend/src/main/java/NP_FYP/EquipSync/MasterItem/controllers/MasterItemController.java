package NP_FYP.EquipSync.MasterItem.controllers;

import NP_FYP.EquipSync.MasterItem.DTO.MasterItemActionResponseDTO;
import NP_FYP.EquipSync.MasterItem.DTO.MasterItemRequestDTO;
import NP_FYP.EquipSync.MasterItem.DTO.MasterItemResponseDTO;

import NP_FYP.EquipSync.MasterItem.service.MasterItemService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/masterItem")
@RequiredArgsConstructor
@Validated
public class MasterItemController {

    private final MasterItemService masterItemService;

    @GetMapping
    public ResponseEntity<List<MasterItemResponseDTO>> getMasterItem () {
        return ResponseEntity.status(HttpStatus.OK).body(masterItemService.findAll());
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ENGINEER')")
    public ResponseEntity<MasterItemActionResponseDTO> createMasterItem (
            @Valid @RequestPart("data") MasterItemRequestDTO data,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(masterItemService.createMasterItem(data, file));
    }

    @PutMapping(value = "/{itemId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MasterItemActionResponseDTO> updateMasterItem (
            @PathVariable @Positive(message = "item_id must be positive") Long itemId,
            @Valid @RequestPart("data") MasterItemRequestDTO data,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(masterItemService.updateMasterItem(itemId, data, file));
    }


    @DeleteMapping("/{itemId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> deleteMasterItem (
            @PathVariable @Positive(message = "item_id must be positive") Long itemId
    ) {
        return ResponseEntity.status(HttpStatus.OK).body(masterItemService.deleteMasterItem(itemId));
    }
}
