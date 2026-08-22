package com.electrofix.data.repository

import com.electrofix.data.model.Rating
import com.electrofix.data.remote.ApiService
import com.electrofix.data.remote.dto.RatingCreateRequestDto
import com.electrofix.data.remote.toDomain

class RatingRepository(private val api: ApiService) {
    suspend fun createRating(
        orderId: String, stars: Int, review: String = "", proofImageUrls: List<String> = emptyList()
    ): ApiResult<Rating> = safeApiCall {
        api.createRating(RatingCreateRequestDto(orderId, stars, review, proofImageUrls)).toDomain()
    }

    suspend fun getTechnicianRatings(technicianId: String): ApiResult<List<Rating>> = safeApiCall {
        api.getTechnicianRatings(technicianId).map { it.toDomain() }
    }
}
