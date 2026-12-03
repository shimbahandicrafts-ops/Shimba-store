package com.example.ui.screens.customer

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.GemstoneEntity
import com.example.data.local.ProductEntity
import com.example.data.model.MainCategory
import com.example.data.model.ProductSortOption
import com.example.ui.components.ProductShowcaseCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    products: List<ProductEntity>,
    gemstones: List<GemstoneEntity>,
    wishlistIds: Set<String>,
    searchQuery: String,
    selectedCategory: MainCategory?,
    selectedGemstone: String?,
    maxPriceFilter: Double?,
    sortOption: ProductSortOption,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (MainCategory?) -> Unit,
    onGemstoneSelect: (String?) -> Unit,
    onMaxPriceSelect: (Double?) -> Unit,
    onSortSelect: (ProductSortOption) -> Unit,
    onClearFilters: () -> Unit,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (String) -> Unit,
    onQuickAdd: (ProductEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilterSheet by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShimbaCream)
    ) {
        // Navy Top Search & Controls Bar
        Surface(
            color = ShimbaNavy,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text(
                    text = selectedCategory?.displayName ?: "Shimba Collection",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ShimbaGoldLight
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search gemstones, statues, SKU...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = ShimbaWhite,
                        unfocusedContainerColor = ShimbaWhite,
                        focusedBorderColor = ShimbaGold,
                        unfocusedBorderColor = ShimbaOutline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("catalog_search_input")
                )
                Spacer(modifier = Modifier.height(10.dp))

                // 4 Main Shopping Categories Chip Strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onCategorySelect(null) },
                        label = { Text("All") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ShimbaGold,
                            selectedLabelColor = ShimbaNavy,
                            containerColor = ShimbaNavyElevated,
                            labelColor = ShimbaCream
                        )
                    )
                    MainCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { onCategorySelect(if (selectedCategory == cat) null else cat) },
                            label = { Text(cat.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ShimbaGold,
                                selectedLabelColor = ShimbaNavy,
                                containerColor = ShimbaNavyElevated,
                                labelColor = ShimbaCream
                            ),
                            modifier = Modifier.testTag("cat_chip_${cat.name}")
                        )
                    }
                }
            }
        }

        // Secondary Filter & Sort Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ShimbaIvory)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${products.size} handcrafted item(s)",
                style = MaterialTheme.typography.bodySmall,
                color = ShimbaSlate
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showFilterSheet = true },
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("catalog_filter_btn")
                ) {
                    Icon(Icons.Filled.FilterList, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (selectedGemstone != null || maxPriceFilter != null) "Filters •" else "Filter",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Box {
                    OutlinedButton(
                        onClick = { showSortMenu = true },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("catalog_sort_btn")
                    ) {
                        Icon(Icons.Filled.Sort, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(sortOption.label, style = MaterialTheme.typography.labelMedium)
                    }
                    DropdownMenu(
                        expanded = showSortMenu,
                        onDismissRequest = { showSortMenu = false }
                    ) {
                        ProductSortOption.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    onSortSelect(option)
                                    showSortMenu = false
                                }
                            )
                        }
                    }
                }
            }
        }

        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "No matching creations found",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ShimbaInk
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Try clearing filters or searching another gemstone or craft.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShimbaSlate
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onClearFilters,
                        colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy)
                    ) {
                        Text("Reset Filters", color = ShimbaGoldLight)
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = if (maxWidth >= 600.dp) 3 else 2
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(products, key = { it.id }) { product ->
                        ProductShowcaseCard(
                            product = product,
                            isWishlisted = wishlistIds.contains(product.id),
                            onProductClick = { onProductClick(product.id) },
                            onWishlistToggle = { onWishlistToggle(product.id) },
                            onQuickAdd = { onQuickAdd(product) }
                        )
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = ShimbaIvory
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text("Refine Collection", style = MaterialTheme.typography.headlineMedium, color = ShimbaInk)
                Spacer(modifier = Modifier.height(14.dp))
                Text("Gemstone", style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedGemstone == null,
                        onClick = { onGemstoneSelect(null) },
                        label = { Text("Any") }
                    )
                    gemstones.forEach { gem ->
                        FilterChip(
                            selected = selectedGemstone.equals(gem.name, ignoreCase = true),
                            onClick = {
                                onGemstoneSelect(
                                    if (selectedGemstone.equals(gem.name, ignoreCase = true)) null else gem.name
                                )
                            },
                            label = { Text(gem.name) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text("Price Ceiling", style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                Spacer(modifier = Modifier.height(8.dp))
                val priceOptions = listOf<Pair<String, Double?>>(
                    "Any Price" to null,
                    "Under ₹1,000" to 1000.0,
                    "Under ₹2,000" to 2000.0,
                    "Under ₹4,000" to 4000.0,
                    "Under ₹6,000" to 6000.0
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    priceOptions.forEach { (label, cap) ->
                        FilterChip(
                            selected = maxPriceFilter == cap,
                            onClick = { onMaxPriceSelect(cap) },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onClearFilters()
                            showFilterSheet = false
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Clear All")
                    }
                    Button(
                        onClick = { showFilterSheet = false },
                        colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Apply Filters", color = ShimbaGoldLight)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
