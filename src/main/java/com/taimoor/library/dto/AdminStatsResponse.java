package com.taimoor.library.dto;

public record AdminStatsResponse(long totalBooks, long totalCopies, long availableCopies,
                                 long totalMembers, long activeLoans, long totalLoans,
                                 long overdueLoans, long totalFinesCollected) {}
