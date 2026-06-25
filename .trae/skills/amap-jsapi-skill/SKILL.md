---
name: "amap-jsapi-skill"
description: "Provides AMap (高德地图) JS API integration guidance for Vue 3 projects. Invoke when implementing map features, geolocation, markers, navigation, or any AMap-related functionality."
---

# AMap JS API Skill (高德地图)

This skill provides comprehensive guidance for integrating and using the AMap (高德地图) JavaScript API in Vue 3 projects, specifically tailored for this project's architecture.

## Project Context

- **Framework**: Vue 3 + Vite
- **AMap Loader**: `@amap/amap-jsapi-loader` ^1.0.1
- **API Version**: AMap JS API 2.0
- **Current API Key**: Configured in Map.vue and MobileMap.vue
- **UI Libraries**: Element Plus (PC), Vant (Mobile)

## When to Invoke This Skill

- Adding or modifying map-related features
- Implementing geolocation or positioning
- Working with map markers, overlays, or info windows
- Implementing navigation or route planning
- Integrating AMap plugins (Scale, ToolBar, Geolocation, etc.)
- Optimizing map performance
- Handling map errors or fallback scenarios
- Converting between coordinate systems

## AMap JS API 2.0 Core Usage Pattern

### Loading AMap

```javascript
import AMapLoader from '@amap/amap-jsapi-loader'

const AMap = await AMapLoader.load({
  key: '<YOUR_AMAP_KEY>',
  version: '2.0',
  plugins: ['AMap.Marker', 'AMap.Scale', 'AMap.ToolBar', 'AMap.Geolocation']
})
```

### Creating a Map Instance

```javascript
const map = new AMap.Map(container, {
  zoom: 14,
  center: [longitude, latitude],
  resizeEnable: true,
  layers: [new AMap.TileLayer()],
  animateEnable: true
})
```

### Adding Markers

```javascript
const marker = new AMap.Marker({
  position: [lng, lat],
  title: 'Marker Title',
  label: {
    content: '<div>Label Content</div>',
    direction: 'top'
  }
})
marker.on('click', () => { /* handle click */ })
map.add(marker)
```

### Geolocation

```javascript
AMap.plugin('AMap.Geolocation', () => {
  const geolocation = new AMap.Geolocation({
    enableHighAccuracy: true,
    timeout: 10000
  })
  map.addControl(geolocation)
  geolocation.getCurrentPosition((status, result) => {
    if (status === 'complete') {
      // result.position: LngLat object
    }
  })
})
```

### Navigation / Route Planning

```javascript
AMap.plugin('AMap.Driving', () => {
  const driving = new AMap.Driving({
    map: map,
    policy: AMap.DrivingPolicy.LEAST_TIME
  })
  driving.search(startLngLat, endLngLat, (status, result) => {
    // Handle route result
  })
})
```

## Available AMap Plugins for JS API 2.0

| Plugin | Description |
|--------|-------------|
| `AMap.Scale` | Scale control |
| `AMap.ToolBar` | Toolbar with zoom/pan |
| `AMap.Geolocation` | Browser geolocation |
| `AMap.Marker` | Map markers |
| `AMap.InfoWindow` | Info popups |
| `AMap.Driving` | Driving route planning |
| `AMap.Walking` | Walking route planning |
| `AMap.Riding` | Cycling route planning |
| `AMap.Transfer` | Public transit route |
| `AMap.AutoComplete` | Address autocomplete |
| `AMap.PlaceSearch` | POI search |
| `AMap.Geocoder` | Address ↔ Coordinates |
| `AMap.DistrictSearch` | Administrative district search |
| `AMap.CircleEditor` | Circle overlay editor |
| `AMap.PolygonEditor` | Polygon overlay editor |
| `AMap.Cluster` | Marker clustering |

## Project-Specific Patterns

### Dual Platform Support (PC + Mobile)

This project uses two separate map views:
- **PC**: `frontend/src/views/Map.vue` (Element Plus)
- **Mobile**: `frontend/src/mobile/views/MobileMap.vue` (Vant)

Both share the same AMap initialization pattern and device utilities from `frontend/src/utils/device.js`.

### Device Utilities

```javascript
import { useDevice, getGeolocation, openNavigation } from '../utils/device.js'

const { isMobile } = useDevice()

// Get current position
const pos = await getGeolocation()

// Open native navigation app
openNavigation(lat, lng, name)
```

### Map Performance Optimization

- Use `animateEnable: false` during initial load, enable after `complete` event
- Parallel load geolocation and AMap API with `Promise.all`
- Destroy map instance in `onUnmounted` lifecycle hook
- Handle tile load errors gracefully

### Error Handling

```javascript
mapInstance.on('error', (e) => {
  if (e && e.type === 'TileLoadError') {
    console.warn('Tile load failed, auto-retrying:', e)
  }
})
```

### Hiding AMap Copyright (CSS)

```css
:deep(.amap-copyright),
:deep(.amap-logo) {
  display: none !important;
}
```

## Coordinate System Notes

- AMap uses GCJ-02 coordinate system (国测局坐标)
- GPS coordinates (WGS-84) need conversion to GCJ-02
- Default center for Wenzhou: `[120.6508, 28.0189]`

## Common Tasks

### Add a Custom Marker with InfoWindow

```javascript
const marker = new AMap.Marker({
  position: [lng, lat],
  title: name
})

const infoWindow = new AMap.InfoWindow({
  content: `<div><h3>${name}</h3><p>${address}</p></div>`,
  offset: new AMap.Pixel(0, -30)
})

marker.on('click', () => {
  infoWindow.open(map, marker.getPosition())
})
```

### Search Nearby POI

```javascript
AMap.plugin('AMap.PlaceSearch', () => {
  const placeSearch = new AMap.PlaceSearch({
    type: '公司企业',
    pageSize: 10,
    pageIndex: 1
  })
  placeSearch.searchNearBy(keyword, center, radius, (status, result) => {
    if (status === 'complete') {
      // result.poiList.pois: array of POI results
    }
  })
})
```

### Draw a Circle Radius

```javascript
const circle = new AMap.Circle({
  center: [lng, lat],
  radius: 5000,
  strokeColor: '#1976d2',
  strokeOpacity: 0.8,
  strokeWeight: 2,
  fillColor: '#1976d2',
  fillOpacity: 0.1
})
map.add(circle)
map.setFitView([circle])
```
