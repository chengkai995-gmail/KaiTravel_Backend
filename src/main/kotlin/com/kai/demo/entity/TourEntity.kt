package com.kai.demo.entity

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.math.BigDecimal
import java.time.LocalDate
import java.time.OffsetDateTime

@Entity
@Table(
    name = "tours",
    indexes = [
        Index(name = "idx_tours_country_city", columnList = "country, city"),
        Index(name = "idx_tours_departure_date", columnList = "departure_date"),
        Index(name = "idx_tours_price", columnList = "price"),
        Index(name = "idx_tours_status", columnList = "status")
    ]
)
class TourEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "tour_code", nullable = false, unique = true, length = 50)
    var tourCode: String,

    @Column(nullable = false, length = 200)
    var title: String,

    @Column(nullable = true, length = 200)
    var subtitle: String? = null,

    @Column(nullable = false, length = 100)
    var country: String,

    @Column(nullable = true, length = 100)
    var city: String? = null,

    @Column(nullable = true, length = 100)
    var region: String? = null,

    @Column(name = "departure_date", nullable = false)
    var departureDate: LocalDate,

    @Column(name = "return_date", nullable = true)
    var returnDate: LocalDate? = null,

    @Column(nullable = false)
    var days: Int,

    @Column(nullable = true)
    var nights: Int? = null,

    @Column(nullable = false, precision = 12, scale = 2)
    var price: BigDecimal,

    @Column(name = "original_price", nullable = true, precision = 12, scale = 2)
    var originalPrice: BigDecimal? = null,

    @Column(name = "seats_total", nullable = false)
    var seatsTotal: Int,

    @Column(name = "seats_available", nullable = false)
    var seatsAvailable: Int,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    var status: TourStatus = TourStatus.AVAILABLE,

    @Column(name = "cover_image_url", nullable = false, columnDefinition = "text")
    var coverImageUrl: String,

    @Column(nullable = true, columnDefinition = "text")
    var description: String? = null,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var highlights: List<String>? = null,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var tags: List<String>? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: OffsetDateTime = OffsetDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime = OffsetDateTime.now(),

    @OneToMany(mappedBy = "tour", cascade = [CascadeType.ALL], orphanRemoval = true)
    val images: MutableList<TourImageEntity> = mutableListOf()
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = OffsetDateTime.now()
    }
}
