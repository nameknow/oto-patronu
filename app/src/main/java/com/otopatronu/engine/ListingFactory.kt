package com.otopatronu.engine

import com.otopatronu.data.AcquisitionChannel
import com.otopatronu.data.ListingTextBank
import com.otopatronu.data.MarketListing
import com.otopatronu.data.PersonaBank
import kotlin.random.Random

object ListingFactory {
    fun enrich(listing: MarketListing, isNew: Boolean = false): MarketListing {
        val detRng = Random(listing.id.hashCode() xor listing.car.uid.hashCode())
        val persona = PersonaBank.pickSellerPersona(listing.archetype, detRng)
        val stories = if (listing.car.storyTags.isEmpty()) {
            CarStoryEngine.assignStories(listing.car, detRng)
        } else {
            listing.car.storyTags
        }
        val enrichedCar = listing.car.copy(storyTags = stories)
        val isUrgent = listing.car.channel == AcquisitionChannel.ACIL_NAKIT || listing.isFlash
        val title = listing.title.ifBlank {
            ListingTextBank.buildTitle(enrichedCar, persona, isUrgent, detRng)
        }
        val description = listing.description.ifBlank {
            if (listing.car.channel == AcquisitionChannel.ICRA_BANKA) {
                "${listing.note} Dosya kapalıdır, eksper izni verilmez; piyasa altı ihale fırsatı."
            } else {
                ListingTextBank.buildDescription(enrichedCar, persona, listing.archetype, detRng)
            }
        }
        val claims = if (listing.claims.isEmpty() && listing.car.canInspect) {
            ClaimEngine.buildInitialClaims(enrichedCar, persona, detRng)
        } else {
            listing.claims
        }
        return listing.copy(
            car = enrichedCar,
            title = title,
            description = description,
            persona = persona,
            claims = claims,
            sellerPatience = listing.archetype.basePatience.coerceIn(55, 100),
            isNew = isNew
        )
    }
}
