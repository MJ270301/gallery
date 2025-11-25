/*
 * Copyright 2025 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.ai.edge.gallery.ui.navigation

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Compare
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState

sealed class BottomNavItem(
  val route: String,
  val label: String,
  val icon: ImageVector,
  val enabled: Boolean = true
) {
  object Home : BottomNavItem(
    route = "home",
    label = "Home",
    icon = Icons.Outlined.Home
  )
  
  object Compare : BottomNavItem(
    route = "compare",
    label = "Compare",
    icon = Icons.Outlined.Compare
  )
  
  object Explore : BottomNavItem(
    route = "explore",
    label = "Explore",
    icon = Icons.Outlined.AutoAwesome
  )
  
  object Settings : BottomNavItem(
    route = "settings",
    label = "Settings",
    icon = Icons.Outlined.Settings
  )
}

@Composable
fun EnhancedBottomNavigationBar(
  navController: NavController,
  modifier: Modifier = Modifier
) {
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Compare,
    BottomNavItem.Explore,
    BottomNavItem.Settings
  )
  
  NavigationBar(
    modifier = modifier,
    containerColor = MaterialTheme.colorScheme.surface,
    contentColor = MaterialTheme.colorScheme.onSurface
  ) {
    bottomNavItems.forEach { item ->
      if (item.enabled) {
        NavigationBarItem(
          icon = {
            Icon(
              imageVector = item.icon,
              contentDescription = item.label
            )
          },
          label = {
            Text(
              text = item.label,
              style = MaterialTheme.typography.labelSmall
            )
          },
          selected = currentRoute == item.route,
          onClick = {
            if (currentRoute != item.route) {
              navController.navigate(item.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                  saveState = true
                }
                launchSingleTop = true
                restoreState = true
              }
            }
          },
          colors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer
          )
        )
      }
    }
  }
}

@Composable
fun FloatingBottomNavigationBar(
  navController: NavController,
  modifier: Modifier = Modifier
) {
  val navBackStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = navBackStackEntry?.destination?.route
  val bottomNavItems = listOf(
    BottomNavItem.Home,
    BottomNavItem.Compare,
    BottomNavItem.Explore,
    BottomNavItem.Settings
  )
  
  Box(
    modifier = modifier.fillMaxWidth(),
    contentAlignment = Alignment.BottomCenter
  ) {
    Card(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 8.dp),
      shape = RoundedCornerShape(16.dp),
      elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
      colors = CardDefaults.cardColors(
        containerColor = MaterialTheme.colorScheme.surface
      )
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
      ) {
        bottomNavItems.forEach { item ->
          if (item.enabled) {
            FloatingNavItem(
              item = item,
              isSelected = currentRoute == item.route,
              onClick = {
                if (currentRoute != item.route) {
                  navController.navigate(item.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                      saveState = true
                    }
                    launchSingleTop = true
                    restoreState = true
                  }
                }
              }
            )
          }
        }
      }
    }
  }
}

@Composable
private fun FloatingNavItem(
  item: BottomNavItem,
  isSelected: Boolean,
  onClick: () -> Unit
) {
  val backgroundColor = if (isSelected) {
    MaterialTheme.colorScheme.primaryContainer
  } else {
    Color.Transparent
  }
  
  val contentColor = if (isSelected) {
    MaterialTheme.colorScheme.onPrimaryContainer
  } else {
    MaterialTheme.colorScheme.onSurfaceVariant
  }
  
  Box(
    modifier = Modifier
      .clip(RoundedCornerShape(12.dp))
      .background(backgroundColor)
      .selectable(selected = isSelected, onClick = onClick)
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .animateContentSize(),
    contentAlignment = Alignment.Center
  ) {
    Row(
      horizontalArrangement = Arrangement.Center,
      verticalAlignment = Alignment.CenterVertically
    ) {
      if (isSelected) {
        Spacer(modifier = Modifier.width(4.dp))
      }
      
      Icon(
        imageVector = item.icon,
        contentDescription = item.label,
        modifier = Modifier.size(20.dp),
        tint = contentColor
      )
      
      if (isSelected) {
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = item.label,
          style = MaterialTheme.typography.labelSmall,
          color = contentColor,
          fontWeight = FontWeight.Medium
        )
      }
    }
  }
}