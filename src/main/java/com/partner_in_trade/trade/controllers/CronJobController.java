package com.partner_in_trade.trade.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;

@RestController
public class CronJobController {
    
    @GetMapping(value = "/uptime", produces = MediaType.TEXT_PLAIN_VALUE)
    public String getUptime() {
        return "Hello we are online";
    }
}
