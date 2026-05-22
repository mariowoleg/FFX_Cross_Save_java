package com.mariowolegg.ffx_cross_saver.controllers;


import com.mariowolegg.ffx_cross_saver.dto.SaveUploadRequestDTO;
import com.mariowolegg.ffx_cross_saver.service.UploadService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("")
public class SaveController {

    private final UploadService uploadService;

    SaveController(UploadService uploadService){
        this.uploadService = uploadService;
    }


    @PostMapping("/upload")
    public ResponseEntity<?> upload_save(@RequestBody SaveUploadRequestDTO request){
        uploadService.handle_data();

        return ResponseEntity.ok("OK");
    }


}
