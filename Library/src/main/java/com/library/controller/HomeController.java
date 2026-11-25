package com.library.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    // Trả về phản hồi đơn giản để kiểm tra Backend đang hoạt động.
    @GetMapping
    public ResponseEntity<String> HomeController() {

        return ResponseEntity.ok("Hi!");
    }
}
