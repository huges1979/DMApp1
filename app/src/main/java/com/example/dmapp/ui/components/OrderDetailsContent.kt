package com.example.dmapp.ui.components

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.dmapp.data.Order
import com.example.dmapp.data.OrderStatus
import java.io.File
import java.io.FileOutputStream
import java.time.format.DateTimeFormatter
import android.widget.Toast
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import androidx.compose.runtime.rememberCoroutineScope

/**
 * Общий компонент для отображения детальной информации о заказе.
 * Используется как в карточке заказа на карте, так и в списке заказов.
 */
@Composable
fun OrderDetailsContent(
    order: Order,
    modifier: Modifier = Modifier,
    onStatusChange: ((Order, OrderStatus) -> Unit)? = null,
    onNotesChange: ((Order, String) -> Unit)? = null,
    onTakePhoto: (() -> Unit)? = null,
    onPhotoClick: ((Uri) -> Unit)? = null
) {
    // Локальное состояние для заметок
    var notesText by remember { mutableStateOf(order.notes ?: "") }
    
    // Определяем цвета для кнопок
    val blueButtonColor = Color(0xFF2196F3) // Светло-синий для "В работу"
    val greenButtonColor = Color(0xFF4CAF50) // Зеленый для "Завершить"
    val whatsappColor = Color(0xFF25D366) // Зеленый цвет WhatsApp
    
    // Получаем контекст для запуска Intent'ов
    val context = LocalContext.current
    val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
    
    // Флаг для защиты от повторных вызовов
    var isSiteOpened by remember { mutableStateOf(false) }
    
    // Функция для копирования номера заказа и открытия сайта
    fun copyOrderNumberAndOpenSite() {
        // Защита от повторных вызовов
        if (isSiteOpened) return
        isSiteOpened = true
        
        try {
            // Копируем номер заказа в буфер обмена
            val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("Номер заказа", order.externalOrderNumber)
            clipboardManager.setPrimaryClip(clip)
            
            // Показываем короткое сообщение пользователю
            android.widget.Toast.makeText(
                context, 
                "Номер заказа ${order.externalOrderNumber} скопирован",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            
            // Открываем сайт курьера (обновлённый адрес kcourier)
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(
                "https://kcourier.detmir.ru/?settings=eyJDbGVhbiI6dHJ1ZSwiQ2FzaFdlYkJhc2VVcmwiOiJodHRwOi8vMTcyLjE2LjQ0LjExNzo4ODgiLCJTaG93SW5zdGFsbE1lc3NhZ2UiOmZhbHNlLCJDdXJyZW5jeVN5bWJvbCI6Ilx1MjBCRCIsIk9yZGVyQWNjZXNzQ29kZVRpbWVvdXQiOjMwLCJEZWZhdWx0T3JkZXJJZFByZWZpeCI6IlNTU1NTIiwiQWxsb3dEZWxldGVPbmx5S21Qcm9kdWN0Ijp0cnVlLCJPcmRlcklkVXBwZXJDYXNlIjp0cnVlLCJVc2VyTmFtZVBhdHRlcm4iOiJeMDAxMDIwMjIwezEsfVxcZHsxLH0kIiwiT3JkZXJJZFBhdHRlcm4iOiJeKFxcRCopKFxcZFx1MDAyQikkIn0="
            ))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            // Если произошла ошибка, логируем её и показываем Toast
            android.util.Log.e("OrderDetailsContent", "Ошибка при открытии сайта: ${e.message}", e)
            android.widget.Toast.makeText(
                context,
                "Ошибка при открытии сайта: ${e.message}",
                android.widget.Toast.LENGTH_LONG
            ).show()
            isSiteOpened = false // Сбрасываем флаг при ошибке
        }
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Время доставки
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Schedule,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Доставка: ${order.deliveryTimeStart.format(DateTimeFormatter.ofPattern("HH:mm"))} - " +
                      "${order.deliveryTimeEnd.format(DateTimeFormatter.ofPattern("HH:mm"))}",
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 16.sp
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        // Адрес
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                Icons.Default.Place,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = order.deliveryAddress,
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
            
            // Иконка для открытия Яндекс Навигатора
            IconButton(
                onClick = {
                    if (order.latitude != null && order.longitude != null) {
                        // Открываем Яндекс Навигатор с маршрутом
                        val uri = Uri.parse("yandexnavi://build_route_on_map?lat_to=${order.latitude}&lon_to=${order.longitude}")
                        val intent = Intent(Intent.ACTION_VIEW, uri)
                        
                        // Проверяем, установлен ли Яндекс Навигатор
                        if (intent.resolveActivity(context.packageManager) != null) {
                            context.startActivity(intent)
                        } else {
                            // Если не установлен, открываем Яндекс Карты в браузере
                            val webUri = Uri.parse("https://yandex.ru/maps/?mode=routes&rtext=~${order.latitude},${order.longitude}")
                            val webIntent = Intent(Intent.ACTION_VIEW, webUri)
                            context.startActivity(webIntent)
                        }
                    } else {
                        // Если координат нет, пытаемся открыть по адресу
                        val escapedAddress = Uri.encode(order.deliveryAddress)
                        val webUri = Uri.parse("https://yandex.ru/maps/?mode=search&text=$escapedAddress")
                        val webIntent = Intent(Intent.ACTION_VIEW, webUri)
                        context.startActivity(webIntent)
                    }
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.Navigation,
                    contentDescription = "Открыть навигатор",
                    tint = Color(0xFF2196F3) // Синий цвет для навигации
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        // ФИО клиента
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Person,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = order.clientName,
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        // Телефон
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Phone,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = order.clientPhone,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 15.sp,
                modifier = Modifier.weight(1f)
            )
            
            // Иконка для звонка
            IconButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL).apply {
                        data = Uri.parse("tel:${order.clientPhone}")
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Rounded.Call,
                    contentDescription = "Позвонить",
                    tint = Color(0xFF2196F3) // Светло-синий для звонка
                )
            }
            
            // Иконка для SMS
            IconButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("smsto:${order.clientPhone}")
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Rounded.Message,
                    contentDescription = "Отправить SMS",
                    tint = Color.Gray
                )
            }
            
            // Иконка для WhatsApp
            IconButton(
                onClick = {
                    val phoneNumber = order.clientPhone.replace(Regex("[^0-9]"), "")
                    try {
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https://api.whatsapp.com/send?phone=$phoneNumber")
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // Если WhatsApp не установлен, открываем веб-версию
                        val webIntent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https://web.whatsapp.com/send?phone=$phoneNumber")
                        }
                        context.startActivity(webIntent)
                    }
                },
                modifier = Modifier.size(36.dp)
            ) {
                // Используем кастомную иконку для WhatsApp
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.dmapp.R.drawable.ic_whatsapp),
                    contentDescription = "Написать в WhatsApp",
                    tint = Color.Unspecified // Не тонируем, так как иконка уже имеет нужный цвет
                )
            }
            
            // Иконка для Telegram
            IconButton(
                onClick = {
                    val phoneNumber = order.clientPhone.replace(Regex("[^0-9+]"), "")
                    // Формируем номер в формате +1234567890
                    val formattedNumber = if (phoneNumber.startsWith("+")) phoneNumber else "+$phoneNumber"
                    try {
                        // Пытаемся открыть Telegram приложение
                        val intent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("tg://resolve?phone=$formattedNumber")
                        }
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        // Если Telegram не установлен, открываем веб-версию
                        val webIntent = Intent(Intent.ACTION_VIEW).apply {
                            data = Uri.parse("https://t.me/+$formattedNumber")
                        }
                        context.startActivity(webIntent)
                    }
                },
                modifier = Modifier.size(36.dp)
            ) {
                // Используем кастомную иконку для Telegram
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.dmapp.R.drawable.ic_telegram),
                    contentDescription = "Написать в Telegram",
                    tint = Color.Unspecified // Не тонируем, так как иконка уже имеет нужный цвет
                )
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )

        if (!order.clientComment.isNullOrBlank()) {
            // Комментарий
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Comment,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = order.clientComment ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 8.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Информация о заказе
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${order.weight} кг",
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 16.sp
                )
                Text(
                    text = "Вес",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${order.volume} м³",
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 16.sp
                )
                Text(
                    text = "Объем",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${order.orderAmount} ₽",
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 16.sp
                )
                Text(
                    text = if (order.isPrepaid) "Оплачен" else "К оплате",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 14.sp,
                    color = if (order.isPrepaid) 
                        MaterialTheme.colorScheme.primary 
                    else 
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        // Заметки к заказу - теперь всегда отображаем секцию заметок
        Spacer(modifier = Modifier.height(24.dp))
        
        Text(
            text = "Заметки",
            style = MaterialTheme.typography.titleMedium,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Поле для ввода заметок
        OutlinedTextField(
            value = notesText,
            onValueChange = { newText ->
                notesText = newText
                // Вызываем обработчик изменения заметок, если он передан
                onNotesChange?.invoke(order, newText)
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Добавьте заметку...", fontSize = 16.sp) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                unfocusedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            ),
            textStyle = LocalTextStyle.current.copy(fontSize = 16.sp),
            minLines = 3,
            maxLines = 5
        )
        
        // Фото заказа
        if (order.photoUri != null) {
            var bitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
            
            // Загружаем изображение
            LaunchedEffect(order.photoUri) {
                try {
                    val uri = Uri.parse(order.photoUri)
                    val inputStream = context.contentResolver.openInputStream(uri)
                    bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream?.close()
                } catch (e: Exception) {
                    println("Ошибка загрузки изображения: ${e.message}")
                }
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(200.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .clickable { onPhotoClick?.invoke(Uri.parse(order.photoUri)) }
                ) {
                    bitmap?.let { loadedBitmap ->
                        Image(
                            bitmap = loadedBitmap.asImageBitmap(),
                            contentDescription = "Фото заказа",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } ?: Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }
                
                // Кнопка WhatsApp
                IconButton(
                    onClick = {
                        try {
                            // Копируем фото в буфер обмена
                            bitmap?.let { photoBitmap ->
                                val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                
                                // Создаем временный файл для фото
                                val tempFile = File.createTempFile("photo_", ".jpg", context.cacheDir)
                                val outputStream = FileOutputStream(tempFile)
                                photoBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, outputStream)
                                outputStream.close()
                                
                                // Создаем URI для файла
                                val photoUri = FileProvider.getUriForFile(
                                    context,
                                    "com.example.dmapp.fileprovider",
                                    tempFile
                                )
                                
                                // Копируем фото в буфер обмена
                                val clip = android.content.ClipData.newUri(
                                    context.contentResolver,
                                    "Фото заказа",
                                    photoUri
                                )
                                clipboardManager.setPrimaryClip(clip)
                                
                                // Показываем уведомление
                                Toast.makeText(
                                    context,
                                    "Фото скопировано в буфер обмена",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            
                            // Открываем WhatsApp
                            val phoneNumber = order.clientPhone.replace(Regex("[^0-9]"), "")
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://api.whatsapp.com/send?phone=$phoneNumber")
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Если WhatsApp не установлен, открываем веб-версию
                            val phoneNumber = order.clientPhone.replace(Regex("[^0-9]"), "")
                            val webIntent = Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse("https://web.whatsapp.com/send?phone=$phoneNumber")
                            }
                            context.startActivity(webIntent)
                        }
                    },
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(48.dp)
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.dmapp.R.drawable.ic_whatsapp),
                        contentDescription = "Отправить в WhatsApp",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                // Кнопка Telegram для отправки фото
                IconButton(
                    onClick = {
                        try {
                            bitmap?.let { photoBitmap ->
                                // Копируем фото в буфер обмена
                                val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                
                                // Создаем временный файл для фото
                                val tempFile = File.createTempFile("photo_", ".jpg", context.cacheDir)
                                val outputStream = FileOutputStream(tempFile)
                                photoBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, outputStream)
                                outputStream.close()
                                
                                // Создаем URI для файла
                                val photoUri = FileProvider.getUriForFile(
                                    context,
                                    "com.example.dmapp.fileprovider",
                                    tempFile
                                )
                                
                                // Копируем фото в буфер обмена
                                val clip = android.content.ClipData.newUri(
                                    context.contentResolver,
                                    "Фото заказа",
                                    photoUri
                                )
                                clipboardManager.setPrimaryClip(clip)
                                
                                // Показываем уведомление
                                Toast.makeText(
                                    context,
                                    "Фото скопировано в буфер обмена",
                                    Toast.LENGTH_SHORT
                                ).show()
                                
                                // Формируем номер телефона
                                val phoneNumber = order.clientPhone.replace(Regex("[^0-9+]"), "")
                                val formattedNumber = if (phoneNumber.startsWith("+")) phoneNumber else "+$phoneNumber"
                                
                                // Открываем Telegram с чатом по номеру телефона
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        data = Uri.parse("tg://resolve?phone=$formattedNumber")
                                    }
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // Если Telegram не установлен, открываем веб-версию
                                    try {
                                        val webIntent = Intent(Intent.ACTION_VIEW).apply {
                                            data = Uri.parse("https://t.me/+$formattedNumber")
                                        }
                                        context.startActivity(webIntent)
                                    } catch (e2: Exception) {
                                        Toast.makeText(
                                            context,
                                            "Telegram не установлен",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Ошибка при подготовке фото",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(48.dp)
                ) {
                    Icon(
                        painter = androidx.compose.ui.res.painterResource(id = com.example.dmapp.R.drawable.ic_telegram),
                        contentDescription = "Отправить фото в Telegram",
                        tint = Color.Unspecified,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            // Отображение даты и времени фотографии
            order.photoDateTime?.let { dateTime ->
                Text(
                    text = "Фото сделано: ${dateTime.format(dateFormatter)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Кнопка сделать фото
        if (onTakePhoto != null) {
            Button(
                onClick = { onTakePhoto() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoCamera,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("СДЕЛАТЬ ФОТО")
            }
        }
        
        // Кнопка смены статуса перемещена в самый низ
        if (onStatusChange != null) {
            Spacer(modifier = Modifier.height(8.dp))
            
            when (order.status) {
                OrderStatus.IN_PROGRESS -> {
                    // Обычная кнопка для завершения заказа
                    var isProcessing by remember { mutableStateOf(false) }
                    val coroutineScope = rememberCoroutineScope()
                    Button(
                        onClick = {
                            // Защита от повторных вызовов
                            if (isProcessing) return@Button
                            isProcessing = true
                            
                            val nextStatus = OrderStatus.COMPLETED
                            // Сначала открываем сайт
                            copyOrderNumberAndOpenSite()
                            // Затем обновляем статус с небольшой задержкой
                            coroutineScope.launch {
                                delay(100) // Небольшая задержка для открытия сайта
                                onStatusChange(order, nextStatus)
                                isProcessing = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50) // Зеленый для "Завершить"
                        )
                    ) {
                        Text(
                            text = "ЗАВЕРШИТЬ",
                            fontSize = 16.sp
                        )
                    }
                }
                else -> {
                    // Обычная кнопка для других статусов
                    Button(
                        onClick = {
                            // Определяем следующий статус
                            val nextStatus = when (order.status) {
                                OrderStatus.NEW -> OrderStatus.IN_PROGRESS
                                OrderStatus.COMPLETED -> OrderStatus.NEW
                                else -> OrderStatus.NEW
                            }
                            
                            // Вызываем обработчик смены статуса
                            onStatusChange(order, nextStatus)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (order.status == OrderStatus.NEW) {
                                    Modifier.border(1.dp, Color.Black, RoundedCornerShape(0.dp))
                                } else {
                                    Modifier
                                }
                            ),
                        shape = RoundedCornerShape(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (order.status) {
                                OrderStatus.NEW -> Color.White // Белый для "В работу"
                                OrderStatus.COMPLETED -> Color.Gray // Серый для "Сбросить"
                                else -> Color.Black
                            },
                            contentColor = when (order.status) {
                                OrderStatus.NEW -> Color.Black // Черный текст на белом фоне
                                else -> Color.White
                            }
                        )
                    ) {
                        Text(
                            text = when (order.status) {
                                OrderStatus.NEW -> "В РАБОТУ"
                                OrderStatus.COMPLETED -> "СБРОСИТЬ"
                                else -> "ИЗМЕНИТЬ СТАТУС"
                            },
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}
