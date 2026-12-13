package com.vidoo.tv.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vidoo.tv.data.repository.VideoSortOption
import com.vidoo.tv.ui.theme.VidooCardBg
import com.vidoo.tv.ui.theme.VidooOrange
import com.vidoo.tv.ui.theme.VidooOrangeVariant
import com.vidoo.tv.ui.theme.VidooSurfaceVariant
import com.vidoo.tv.ui.theme.VidooTextPrimary
import com.vidoo.tv.util.AppStrings
import com.vidoo.tv.util.LocalAppStrings

fun VideoSortOption.getLocalizedLabel(strings: AppStrings): String = when (this) {
    VideoSortOption.DATE_DESC -> strings.sortNewest
    VideoSortOption.DATE_ASC -> strings.sortOldest
    VideoSortOption.NAME_ASC -> strings.sortNameAsc
    VideoSortOption.NAME_DESC -> strings.sortNameDesc
    VideoSortOption.SIZE_DESC -> strings.sortSizeLargest
    VideoSortOption.SIZE_ASC -> strings.sortSizeSmallest
}

@Composable
fun SortDialog(
    currentSort: VideoSortOption,
    onSortSelected: (VideoSortOption) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = VidooCardBg,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.Sort, contentDescription = null, tint = VidooOrangeVariant)
                Text(
                    text = strings.sortDialogTitle,
                    color = VidooTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                VideoSortOption.entries.forEach { option ->
                    val isSelected = option == currentSort
                    Surface(
                        onClick = {
                            onSortSelected(option)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) VidooOrange.copy(alpha = 0.16f) else VidooSurfaceVariant.copy(alpha = 0.55f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.getLocalizedLabel(strings),
                                color = if (isSelected) VidooOrangeVariant else VidooTextPrimary,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = VidooOrangeVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close, color = VidooOrange, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
