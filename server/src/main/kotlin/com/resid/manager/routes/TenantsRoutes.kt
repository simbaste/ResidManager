package com.resid.manager.routes

import com.resid.manager.dto.TenantClaimRequest
import com.resid.manager.dto.TenantCreateRequest
import com.resid.manager.dto.TenantUpdateRequest
import com.resid.manager.service.TenantService
import com.resid.manager.service.executeRequest
import com.resid.manager.service.getPathUuid
import com.resid.manager.service.getRequesterUuid
import io.ktor.http.HttpStatusCode
import io.ktor.server.auth.authenticate
import io.ktor.server.request.receive
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.tenantsRoutes() {
    route("/api/tenants") {
        authenticate("auth-jwt") {
            // Claim/associer un dossier locataire avec un code d'invitation (par le locataire connecté)
            post("/claim") {
                call.executeRequest(HttpStatusCode.OK) {
                    val requesterUuid = call.getRequesterUuid()
                    val request = call.receive<TenantClaimRequest>()
                    TenantService.claimTenant(requesterUuid, request.code)
                }
            }

            // Obtenir une fiche locataire par ID
            get("/{tenantId}") {
                call.executeRequest(HttpStatusCode.OK) {
                    val requesterUuid = call.getRequesterUuid()
                    val tenantUuid = call.getPathUuid("tenantId")
                    TenantService.getTenantById(requesterUuid, tenantUuid)
                }
            }

            // Mettre à jour une fiche locataire
            put("/{tenantId}") {
                call.executeRequest(HttpStatusCode.OK) {
                    val requesterUuid = call.getRequesterUuid()
                    val tenantUuid = call.getPathUuid("tenantId")
                    val request = call.receive<TenantUpdateRequest>()
                    TenantService.updateTenant(requesterUuid, tenantUuid, request)
                }
            }

            // Générer ou rafraîchir un code d'association (Gestionnaire)
            post("/{tenantId}/generate-code") {
                call.executeRequest(HttpStatusCode.OK) {
                    val requesterUuid = call.getRequesterUuid()
                    val tenantUuid = call.getPathUuid("tenantId")
                    TenantService.generateOrRefreshCode(requesterUuid, tenantUuid)
                }
            }

            // Supprimer une fiche locataire
            delete("/{tenantId}") {
                call.executeRequest(HttpStatusCode.OK) {
                    val requesterUuid = call.getRequesterUuid()
                    val tenantUuid = call.getPathUuid("tenantId")
                    TenantService.deleteTenant(requesterUuid, tenantUuid)
                    mapOf("status" to "deleted")
                }
            }
        }
    }

    route("/api/residences/{residenceId}/tenants") {
        authenticate("auth-jwt") {
            // Lister tous les locataires d'une résidence
            get {
                call.executeRequest(HttpStatusCode.OK) {
                    val requesterUuid = call.getRequesterUuid()
                    val residenceUuid = call.getPathUuid("residenceId")
                    TenantService.getTenantsByResidence(requesterUuid, residenceUuid)
                }
            }

            // Créer une fiche locataire dans une résidence
            post {
                call.executeRequest(HttpStatusCode.Created) {
                    val requesterUuid = call.getRequesterUuid()
                    val residenceUuid = call.getPathUuid("residenceId")
                    val request = call.receive<TenantCreateRequest>()
                    TenantService.createTenant(requesterUuid, residenceUuid, request)
                }
            }
        }
    }
}
