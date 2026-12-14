package com.resid.manager.features.tenants.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.resid.manager.dto.TenantDto

@Composable
fun TenantAssociationCard(
    modifier: Modifier = Modifier,
    tenant: TenantDto,
    isLoading: Boolean = false,
    onGenerateCode: () -> Unit
) {
    val clipboardManager = LocalClipboardManager.current

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (tenant.isLinked) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (tenant.isLinked) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Compte associé",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Compte utilisateur associé",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Compte non associé",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                    Text(
                        text = "Compte non associé (Fiche administrative locale)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            if (tenant.isLinked) {
                Text(
                    text = "Le locataire a associé son compte personnel le ${tenant.linkedAt ?: "date inconnue"}. Il peut consulter son bail en toute autonomie.",
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                Text(
                    text = "Ce locataire n'a pas encore relié son compte. Vous pouvez lui transmettre un code d'association sécurisé.",
                    style = MaterialTheme.typography.bodyMedium
                )

                if (!tenant.invitationToken.isNullOrBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Code d'association : ${tenant.invitationToken}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            if (tenant.invitationExpiresAt != null) {
                                Text(
                                    text = "Expire le : ${tenant.invitationExpiresAt}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(tenant.invitationToken ?: ""))
                            }
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Copier")
                            Text(" Copier", modifier = Modifier.padding(start = 4.dp))
                        }
                    }
                }

                Button(
                    onClick = onGenerateCode,
                    enabled = !isLoading,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Text(
                            text = if (tenant.invitationToken.isNullOrBlank()) "Générer un code d'invitation" else "Régénérer le code",
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
