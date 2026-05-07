package com.kai.demo.entity

import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.math.BigDecimal
import java.time.OffsetDateTime

@Entity
@Table(
    name = "home_section_items",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_home_section_items_section_item_key",
            columnNames = ["section_id", "item_key"]
        )
    ],
    indexes = [
        Index(name = "idx_hsi_section_sort", columnList = "section_id, enabled, sort"),
        Index(name = "idx_hsi_online_offline", columnList = "online_at, offline_at")
    ]
)
class HomeSectionItemEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", nullable = false)
    var section: HomeSectionEntity,

    @Column(name = "item_key", nullable = false, length = 100)
    var itemKey: String,

    @Column(nullable = false, length = 200)
    var title: String,

    @Column(nullable = true, length = 200)
    var subtitle: String? = null,

    @Column(nullable = true, length = 100)
    var label: String? = null,

    @Column(nullable = true, columnDefinition = "text")
    var description: String? = null,

    @Column(name = "image_url", nullable = false, columnDefinition = "text")
    var imageUrl: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false, length = 50)
    var targetType: HomeItemTargetType,

    @Column(name = "target_url", nullable = true, columnDefinition = "text")
    var targetUrl: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_tour_id", nullable = true)
    var targetTour: TourEntity? = null,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "target_query", columnDefinition = "jsonb")
    var targetQuery: Map<String, Any>? = null,

    @Column(nullable = true, precision = 12, scale = 2)
    var price: BigDecimal? = null,

    @Column(name = "discount_price", nullable = true, precision = 12, scale = 2)
    var discountPrice: BigDecimal? = null,

    @Column(nullable = false)
    var sort: Int = 0,

    @Column(name = "high_recommend", nullable = false)
    var highRecommend: Boolean = false,

    @Column(name = "is_new", nullable = false)
    var isNew: Boolean = false,

    @Column(name = "online_at", nullable = false)
    var onlineAt: OffsetDateTime,

    @Column(name = "offline_at", nullable = false)
    var offlineAt: OffsetDateTime,

    @Column(nullable = false)
    var enabled: Boolean = true,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime = OffsetDateTime.now()
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = OffsetDateTime.now()
    }
}
