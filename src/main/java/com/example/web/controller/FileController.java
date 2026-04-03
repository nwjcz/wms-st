package com.example.web.controller;

import com.example.web.tools.AliyunOSSOperator;
import com.example.web.tools.dto.FileResultDto;
import com.example.web.tools.exception.CustomException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;

/**
 * 文件上传接口
 */
@RestController
@RequestMapping("/File")
public class FileController {

    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;

    /**
     * 批量文件上传到阿里云OSS
     */
    @PostMapping("/BatchUpload")
    public ArrayList<FileResultDto> uploadFile(
            @RequestParam("file") MultipartFile[] files,
            HttpServletRequest request) {

        ArrayList<FileResultDto> fileResultDtos = new ArrayList<>();

        // 验证文件数组
        if (files == null || files.length == 0) {
            throw new CustomException("请选择要上传的文件");
        }

        // 循环处理文件
        for (MultipartFile file : files) {
            // 基础验证
            if (file.isEmpty()) {
                throw new CustomException("文件不能为空");
            }
            if (file.getSize() <= 0) {
                throw new CustomException("上传的文件不能为空!请重新上传");
            }

            try {
                // 调用阿里云OSS工具类上传
                String originalFilename = file.getOriginalFilename();
                String ossUrl = aliyunOSSOperator.upload(file.getBytes(), originalFilename);

                // 添加到返回结果
                fileResultDtos.add(new FileResultDto(ossUrl, originalFilename));
            } catch (Exception e) {
                throw new CustomException("文件上传失败: " + e.getMessage());
            }
        }

        return fileResultDtos;
    }
}