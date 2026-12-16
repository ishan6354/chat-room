package com.stranger.chatapp.api;

import com.stranger.chatapp.api.dto.request.RegisterDeviceRequest;
import com.stranger.chatapp.security.CurrentUser;
import com.stranger.chatapp.service.DeviceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/devices")
@RequiredArgsConstructor
public class DeviceController {

    private final DeviceService deviceService;
    private final CurrentUser currentUser;

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void register(
            Authentication authentication,
            @Valid @RequestBody RegisterDeviceRequest request
    ) {
        deviceService.register(
                currentUser.id(authentication),
                request
        );
    }
}
