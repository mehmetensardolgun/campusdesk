package com.campusdesk.service;

import com.campusdesk.core.Category;
import com.campusdesk.core.Level;

public record NewTicket(String title, String description, Category category, Level impact, Level urgency) { }
