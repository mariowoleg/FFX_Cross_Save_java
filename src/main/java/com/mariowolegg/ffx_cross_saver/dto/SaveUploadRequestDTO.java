package com.mariowolegg.ffx_cross_saver.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveUploadRequestDTO {
    Long user_id;
    String slot_name;
    String platform;
    String server_url;
}
