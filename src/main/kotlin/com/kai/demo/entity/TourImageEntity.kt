package com.kai.demo.entity

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(
    name = "tour_images",
    indexes = [Index(name = "idx_tour_images_tour_sort", columnList = "tour_id, sort")]
)
class TourImageEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tour_id", nullable = false)
    var tour: TourEntity,

    @Column(name = "image_url", nullable = false, columnDefinition = "text")
    var imageUrl: String,

    @Column(name = "alt_text", nullable = true, length = 200)
    var altText: String? = null,

    @Column(nullable = false)
    var sort: Int = 0,

    @Column(name = "is_cover", nullable = false)
    var isCover: Boolean = false,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now()
)
