package com.ideatech.ecoscan.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

@Composable
fun AnimatedGradientTextField(
	value: String,
	onValueChange: (String) -> Unit,
	placeholder: String,
	modifier: Modifier = Modifier,
	keyboardOptions: KeyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
) {
	var isFocused by remember { mutableStateOf(false) }
	val borderColor by animateColorAsState(
		targetValue = if (isFocused) Color(0xFF4CAF50) else Color.Gray,
		label = "borderAnim"
	)

	OutlinedTextField(
		value = value,
		onValueChange = onValueChange,
		placeholder = { Text(placeholder, color = Color.Gray) },
		singleLine = true,
		modifier = modifier
			.fillMaxWidth()
			.onFocusChanged { isFocused = it.isFocused }
			.border(
				width = if (isFocused) 2.dp else 1.dp,
				color = borderColor,
				shape = RoundedCornerShape(12.dp)
			),
		shape = RoundedCornerShape(12.dp),
		colors = OutlinedTextFieldDefaults.colors(
			focusedBorderColor = Color.Transparent,
			unfocusedBorderColor = Color.Transparent
		),
		keyboardOptions = keyboardOptions
	)
}

@Composable
fun GradientButton(
	text: String,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	val gradient = Brush.horizontalGradient(listOf(Color(0xFF4CAF50), Color(0xFF2E7D32)))
	Button(
		onClick = onClick,
		modifier = modifier
			.fillMaxWidth()
			.height(48.dp)
			.background(gradient, RoundedCornerShape(12.dp)),
		shape = RoundedCornerShape(12.dp),
		colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
		contentPadding = PaddingValues()
	) {
		Text(
			text = text,
			modifier = Modifier.fillMaxWidth(),
			color = Color.White,
			textAlign = androidx.compose.ui.text.style.TextAlign.Center
		)
	}
}

@Composable
fun SmallGradientButton(
	text: String,
	onClick: () -> Unit,
	modifier: Modifier = Modifier
) {
	val gradient = Brush.horizontalGradient(listOf(Color(0xFF4CAF50), Color(0xFF2E7D32)))
	Button(
		onClick = onClick,
		modifier = modifier
			.height(36.dp)
			.background(gradient, RoundedCornerShape(10.dp)),
		shape = RoundedCornerShape(10.dp),
		colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
		contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
	) {
		Text(
			text = text,
			color = Color.White,
			modifier = Modifier.fillMaxWidth(),
			textAlign = androidx.compose.ui.text.style.TextAlign.Center
		)
	}
}


