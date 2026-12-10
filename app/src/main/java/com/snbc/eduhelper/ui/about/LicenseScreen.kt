package com.snbc.eduhelper.ui.about

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.snbc.eduhelper.ui.common.AppPage
import com.snbc.eduhelper.ui.common.AppTokens
import com.snbc.eduhelper.ui.common.LiquidGlassCard
import com.snbc.eduhelper.ui.common.LiquidGlassCapsule
import com.snbc.eduhelper.ui.common.isScrolledBack
import com.snbc.eduhelper.ui.common.pageScroll
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Next
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** Lists the open-source projects the app is built on. Tap one to open its repository. */
@Composable
fun LicenseScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val libraries = remember { ThirdPartyLicensesData.libraries }
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()

    BackHandler(onBack = onBack)

    AppPage(
        title = "第三方开源声明",
        subtitle = "Third-Party Licenses (${libraries.size})",
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        isContentScrolled = isScrolledBack(listState),
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .pageScroll(scrollBehavior),
            overscrollEffect = null,
            contentPadding = PaddingValues(
                top = innerPadding.calculateTopPadding(),
                bottom = 32.dp
            )
        ) {
            item(key = "lead") {
                Text(
                    text = "本项目基于以下优秀的开源软件与组件构建，向所有开源项目作者及贡献者致以崇高的敬意。",
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    lineHeight = AppTokens.BodyLineHeight,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(
                        start = AppTokens.PageMargin + AppTokens.CardPadding,
                        end = AppTokens.PageMargin + AppTokens.CardPadding,
                        top = 8.dp,
                        bottom = 16.dp
                    )
                )
            }

            itemsIndexed(
                items = libraries,
                key = { _, lib -> lib.artifact }
            ) { _, library ->
                LicenseLibraryCard(
                    library = library,
                    onClick = {
                        if (library.url.isNotBlank()) {
                            uriHandler.openUri(library.url)
                        }
                    },
                    modifier = Modifier
                        .padding(horizontal = AppTokens.PageMargin)
                        .padding(bottom = 10.dp)
                )
            }
        }
    }
}

/** One project: its name, the licence it is under, its version, and what it does. */
@Composable
private fun LicenseLibraryCard(
    library: ThirdPartyLibrary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MiuixTheme.colorScheme

    LiquidGlassCard(
        onClick = onClick,
        shape = AppTokens.TileShape,
        elevation = 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = library.name,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                    fontSize = MiuixTheme.textStyles.headline2.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                LiquidGlassCapsule(text = library.license, isHighlight = true)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "v${library.version}",
                    fontSize = MiuixTheme.textStyles.footnote2.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurfaceVariantSummary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Next, weight = SymbolWeights.Light),
                    contentDescription = null,
                    modifier = Modifier
                        .size(width = 8.dp, height = 14.dp)
                        .wrapContentSize(unbounded = true)
                        .size(width = 10.dp, height = 28.dp),
                    tint = colors.onSurfaceVariantActions
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = library.artifact,
                fontSize = MiuixTheme.textStyles.footnote2.fontSize,
                color = colors.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = library.description,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                lineHeight = AppTokens.BodyLineHeight,
                color = colors.onSurface.copy(alpha = 0.85f)
            )
        }
    }
}
