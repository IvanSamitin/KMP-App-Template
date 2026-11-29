package com.jetbrains.kmpapp.presentation.feature_payment

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter

import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jetbrains.kmpapp.presentation.ui.components.CustomTopAppBar

import com.jetbrains.kmpapp.presentation.ui.components.ErrorState
import com.jetbrains.kmpapp.presentation.ui.components.LoadingIndicator
import com.jetbrains.kmpapp.presentation.ui.components.OrderItem
import com.jetbrains.kmpapp.presentation.ui.util.VisualTransformation.creditCardDateLambda
import com.jetbrains.kmpapp.presentation.ui.util.VisualTransformation.creditCardLambda
import kmp_app_template.composeapp.generated.resources.Res
import kmp_app_template.composeapp.generated.resources.app_name
import kmp_app_template.composeapp.generated.resources.mastercard_logo_outlined
import kmp_app_template.composeapp.generated.resources.visa_logo_outlined
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun PaymentRoot(
    viewModel: PaymentViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    PaymentScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    state: PaymentState,
    onAction: (PaymentAction) -> Unit,
) {
    Column {

        CustomTopAppBar(
            titleText = "Оплата",
            backClick = { onAction(PaymentAction.UpdateAlertDialog) }
        )
        Column(
            Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Face, contentDescription = null)
                Text(text = "PIDRBANK", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(24.dp))
            Card {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(Res.string.app_name),
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "${state.summaryPrice}P",
                            style = MaterialTheme.typography.headlineLarge
                        )
                    }
                    ElevatedCard {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

            Card {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Text(text = "Картой", style = MaterialTheme.typography.headlineSmall)
                    OutlinedTextField(
                        value = state.cardNumber,
                        onValueChange = {
                            val filtered = it.filter { it.isDigit() }.take(16)
                            onAction(PaymentAction.CardNumberChange(filtered))
                        },
                        isError = state.cardNumberError != null,
                        label = {
                            Text(text = "Номер карты")
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next
                        ),
                        visualTransformation = creditCardLambda,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (state.cardNumberError != null) {
                        Text(
                            text = state.cardNumberError.asString(),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.align(Alignment.End)
                        )
                    }

                    Row {
                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = state.cardDate,
                                onValueChange = {
                                    val filtered = it.filter { it.isDigit() }.take(4)
                                    onAction(PaymentAction.CardDateChange(filtered))
                                },
                                isError = state.cardDateError != null,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Next
                                ),
                                visualTransformation = creditCardDateLambda,
                                label = {
                                    Text(text = "Месяц / Год")
                                },
                            )
                            if (state.cardDateError != null) {
                                Text(
                                    text = state.cardDateError.asString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }

                        Spacer(Modifier.width(16.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = state.cvcNumber,
                                onValueChange = {
                                    val filtered = it.filter { it.isDigit() }.take(3)
                                    onAction(PaymentAction.CvcNumberChange(filtered))
                                },
                                label = {
                                    Text(text = "CVC / CVV")
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                    imeAction = ImeAction.Done
                                ),
                                visualTransformation = PasswordVisualTransformation(),
                                isError = state.cvcNumberError != null,
                            )
                            if (state.cvcNumberError != null) {
                                Text(
                                    text = state.cvcNumberError.asString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                    Button(onClick = {
                        onAction(PaymentAction.Submit)
                    }, modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Оплатить")
                    }

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.mastercard_logo_outlined),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(Color.Gray)
                        )
                        Spacer(Modifier.width(4.dp))
                        Image(
                            painter = painterResource(Res.drawable.visa_logo_outlined),
                            contentDescription = null,
                            Modifier.size(35.dp),
                            colorFilter = ColorFilter.tint(Color.Gray)
                        )
                    }
                }
            }
        }
    }
    if (state.isCancelAlert) {
        AlertDialog(
            onDismissRequest = {
                onAction(PaymentAction.UpdateAlertDialog)
            },
            icon = {
                Icon(imageVector = Icons.Default.Warning, contentDescription = null)
            },
            title = {
                Text(text = "Отменить заказ?")
            },
            confirmButton = {
                Button(onClick = {
                    onAction(PaymentAction.UpdateAlertDialog)
                }, modifier = Modifier.fillMaxWidth(0.4f)) {
                    Text(text = "Нет")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    onAction(PaymentAction.NavigateBack)
                }, modifier = Modifier.fillMaxWidth(0.4f)) {
                    Text(text = "Да")
                }
            }
        )
    }

    if (state.isOrderDialogOpen) {
        Dialog(
            onDismissRequest = {
                onAction(PaymentAction.OpenOrderDialog)
            }
        ) {
            when {
                state.orderLoading -> {
                    LoadingIndicator()
                }

                state.order != null -> {
                    Card {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Билет оформлен!",
                                style = MaterialTheme.typography.headlineMedium
                            )

                            Spacer(Modifier.height(8.dp))

                            OrderItem(order = state.order, modifier = Modifier.height(450.dp))

                            Spacer(Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    onAction(PaymentAction.NavigateHome)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = "На главную")
                            }
                        }
                    }
                }

                state.orderError -> {
                    ErrorState(
                        onClick = {
                            onAction(PaymentAction.NavigateHome)
                        },
                        errorText = "Произошла ошибка"
                    )
                }
            }
        }
    }
}
