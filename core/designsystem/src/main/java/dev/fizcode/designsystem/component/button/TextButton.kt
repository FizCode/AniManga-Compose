package dev.fizcode.designsystem.component.button

import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun SimpleTextButton(
    modifier: Modifier = Modifier,
    text: String,
    onClickButton: () -> Unit
) {
    TextButton(
        modifier = modifier,
        onClick = onClickButton
    ) {
        Text(
            text = text
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SimpleTextButtonPreview() {
    SimpleTextButton(text = "See All", onClickButton = {})
}
