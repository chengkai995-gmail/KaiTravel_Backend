package com.kai.demo.entity

import jakarta.persistence.*
import java.time.OffsetDateTime

@Entity
@Table(
    name = "home_sections",
    indexes = [Index(name = "idx_home_sections_enabled_sort", columnList = "enabled, sort")]
)
class HomeSectionEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null,

    @Column(name = "section_key", nullable = false, unique = true, length = 100)
    var sectionKey: String,

    @Enumerated(EnumType.STRING)
    @Column(name = "section_type", nullable = false, length = 50)
    var sectionType: HomeSectionType,

    @Column(nullable = false, length = 200)
    var title: String,

    @Column(nullable = true, length = 200)
    var subtitle: String? = null,

    @Column(name = "display_limit", nullable = false)
    var displayLimit: Int = 10,

    @Column(nullable = false)
    var sort: Int = 0,

    @Column(nullable = false)
    var enabled: Boolean = true,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: OffsetDateTime = OffsetDateTime.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: OffsetDateTime = OffsetDateTime.now(),

    @OneToMany(mappedBy = "section", fetch = FetchType.LAZY)
    val items: MutableList<HomeSectionItemEntity> = mutableListOf()
) {
    @PreUpdate
    fun preUpdate() {
        updatedAt = OffsetDateTime.now()
    }
}
