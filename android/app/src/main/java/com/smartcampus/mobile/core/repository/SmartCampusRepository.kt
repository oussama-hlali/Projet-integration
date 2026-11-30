package com.smartcampus.mobile.core.repository

import com.smartcampus.mobile.R
import com.smartcampus.mobile.core.model.dto.AnnouncementDto
import com.smartcampus.mobile.core.model.dto.AvailabilityDto
import com.smartcampus.mobile.core.model.dto.CafeteriaMenuDto
import com.smartcampus.mobile.core.model.dto.CafeteriaOrderDto
import com.smartcampus.mobile.core.model.dto.CancelOrderDto
import com.smartcampus.mobile.core.model.dto.EventDto
import com.smartcampus.mobile.core.model.dto.InterestDto
import com.smartcampus.mobile.core.model.dto.LostFoundItemDto
import com.smartcampus.mobile.core.model.dto.MenuItemDto
import com.smartcampus.mobile.core.model.dto.NotificationDto
import com.smartcampus.mobile.core.model.dto.RegistrationDto
import com.smartcampus.mobile.core.model.dto.RegistrationStatusDto
import com.smartcampus.mobile.core.model.dto.ReservationDto
import com.smartcampus.mobile.core.model.dto.RoomDto
import com.smartcampus.mobile.core.network.ApiClient
import com.smartcampus.mobile.core.network.ApiServices.SmartApi
import com.smartcampus.mobile.core.network.serviceUnavailableMessage
import com.smartcampus.mobile.core.util.AppStrings
import retrofit2.HttpException
import java.io.IOException

/**
 * Repository unique pour les données du campus.
 * Volontairement simple : une fonction par action.
 */
class SmartCampusRepository(
    private val api: SmartApi,
    private val apiClient: ApiClient
) {

    suspend fun rooms(query: String? = null): List<RoomDto> =
        safeCall { api.rooms(q = query) }

    suspend fun room(id: String): RoomDto =
        safeCall { api.room(id) }

    suspend fun availability(roomId: String, from: String, to: String): AvailabilityDto =
        safeCall { api.availability(roomId, from, to) }

    suspend fun reservations(userId: String): List<ReservationDto> =
        safeCall { api.reservations(userId = userId) }

    suspend fun reservation(id: String): ReservationDto =
        safeCall { api.reservation(id) }

    suspend fun createReservation(body: Map<String, Any>): ReservationDto =
        safeCall { api.createReservation(body) }

    suspend fun cancelReservation(id: String): ReservationDto =
        safeCall { api.cancelReservation(id) }

    suspend fun events(category: String? = null): List<EventDto> =
        safeCall { api.events(category = category) }

    suspend fun event(id: String): EventDto =
        safeCall { api.event(id) }

    suspend fun createEvent(body: Map<String, Any>): EventDto =
        safeCall { api.createEvent(body) }

    suspend fun updateEvent(id: String, body: Map<String, Any>): EventDto =
        safeCall { api.updateEvent(id, body) }

    suspend fun deleteEvent(id: String) {
        safeCall { api.deleteEvent(id) }
    }

    suspend fun interestStatus(id: String, userId: String): InterestDto =
        safeCall { api.interestStatus(id, userId) }

    suspend fun toggleInterest(id: String, userId: String): InterestDto =
        safeCall { api.toggleInterest(id, userId) }

    suspend fun myRegistration(id: String, userId: String): RegistrationStatusDto =
        safeCall { api.myRegistration(id, userId) }

    suspend fun registerToEvent(id: String, userId: String): RegistrationDto =
        safeCall { api.registerToEvent(id, userId) }

    suspend fun unregisterFromEvent(id: String, userId: String) {
        safeCall { api.unregisterFromEvent(id, userId) }
    }

    suspend fun announcements(): List<AnnouncementDto> =
        safeCall { api.announcements() }

    suspend fun announcement(id: String): AnnouncementDto =
        safeCall { api.announcement(id) }

    suspend fun createAnnouncement(body: Map<String, Any>): AnnouncementDto =
        safeCall { api.createAnnouncement(body) }

    suspend fun updateAnnouncement(id: String, body: Map<String, Any>): AnnouncementDto =
        safeCall { api.updateAnnouncement(id, body) }

    suspend fun deleteAnnouncement(id: String) {
        safeCall { api.deleteAnnouncement(id) }
    }

    suspend fun todayMenu(): CafeteriaMenuDto =
        safeCall { api.todayMenu() }

    /**
     * Dernier menu publié, ou null s'il n'y en a aucun.
     * Évite le 200 vide de /menus/today quand aucun menu n'est prévu aujourd'hui.
     */
    suspend fun latestMenu(): CafeteriaMenuDto? = safeCall {
        api.menus()
            .filter { it.id.isNotBlank() }
            .maxByOrNull { it.date }
    }

    suspend fun menuItems(menuId: String): List<MenuItemDto> =
        safeCall { api.menuItems(menuId) }

    suspend fun orders(userId: String): List<CafeteriaOrderDto> =
        safeCall { api.orders(userId) }

    /** Vrai si une commande existe déjà pour ce triplet (le backend refuse un doublon). */
    suspend fun hasReserved(menuId: String, itemId: String, userId: String): Boolean =
        safeCall { api.hasReserved(menuId, itemId, userId)["reserved"] == true }

    suspend fun reserveOrder(key: String, body: Map<String, Any>): CafeteriaOrderDto =
        safeCall { api.reserveOrder(key, body) }

    suspend fun cancelOrder(id: String, userId: String): CancelOrderDto =
        safeCall { api.cancelOrder(id, userId) }

    suspend fun notifications(userId: String): List<NotificationDto> =
        safeCall { api.notifications(userId) }

    suspend fun unreadCount(userId: String): Int =
        safeCall { api.unreadCount(userId).count }

    suspend fun markNotificationRead(id: String) {
        safeCall { api.markNotificationRead(id, mapOf("read" to true)) }
    }

    suspend fun readAllNotifications(userId: String) {
        safeCall { api.readAllNotifications(userId) }
    }

    suspend fun deleteNotification(id: String) {
        safeCall { api.deleteNotification(id) }
    }

    suspend fun lostFound(status: String? = null, query: String? = null): List<LostFoundItemDto> =
        safeCall { api.lostFound(status, query) }

    suspend fun lostFoundItem(id: String): LostFoundItemDto =
        safeCall { api.lostFoundItem(id) }

    suspend fun createLostFound(body: Map<String, Any>): LostFoundItemDto =
        safeCall { api.createLostFound(body) }

    suspend fun claimLostFound(id: String): LostFoundItemDto =
        safeCall { api.claimLostFound(id) }

    private suspend fun <T> safeCall(block: suspend () -> T): T {
        return try {
            block()
        } catch (e: HttpException) {
            throw Exception(apiClient.parseError(e.response()?.errorBody()))
        } catch (e: IOException) {
            throw Exception(serviceUnavailableMessage(e))
        } catch (e: Exception) {
            throw Exception(e.message?.takeIf { it.isNotBlank() } ?: AppStrings.get(R.string.error_unknown))
        }
    }
}
