---
name: "amap-lbs-skill"
description: "Provides AMap LBS Web Service API guidance for server-side integration. Invoke when implementing geocoding, reverse geocoding, distance calculation, IP location, route planning, district query, or any AMap REST API calls."
---

# AMap LBS Web Service API Skill (高德地图LBS服务端API)

This skill provides comprehensive guidance for integrating AMap LBS (Location-Based Services) Web Service REST APIs on the server side. These are HTTP-based APIs called from the backend, distinct from the client-side JS API.

## Project Context

- **Backend**: Node.js + Express (ESM)
- **API Key Config**: `AMAP_API_KEY` in `backend/.env`
- **Base URL**: `https://restapi.amap.com/v3`
- **Base URL (v5)**: `https://restapi.amap.com/v5`
- **Coordinate System**: GCJ-02 (国测局坐标/火星坐标系)
- **Default Wenzhou Center**: `120.6508,28.0189`

## When to Invoke This Skill

- Implementing server-side geocoding or reverse geocoding
- Calculating distances between coordinates
- IP-based location detection
- Route planning (driving, walking, cycling, transit)
- Administrative district queries
- Weather queries by region
- Coordinate system conversion (WGS-84 → GCJ-02)
- Creating backend proxy endpoints for AMap APIs
- Any server-side AMap REST API integration

## API Overview

All AMap Web Service APIs use HTTP GET requests. Required parameter: `key` (your AMap API Key).

### Common Response Structure

```json
{
  "status": "1",
  "info": "OK",
  "infocode": "10000",
  ...
}
```

| infocode | Meaning |
|----------|---------|
| 10000 | OK |
| 10001 | Key不存在或被禁用 |
| 10002 | 没有权限使用此服务 |
| 10003 | 日调用量超限 |
| 10004 | QPS超限 |
| 10005 | IP白名单限制 |
| 10006 | 请求参数错误 |
| 10007 | 数字签名错误 |
| 10009 | 请求key与绑定平台不符 |
| 10010 | IP白名单不正确 |
| 10012 | 请求服务被禁用 |
| 10013 | Key被删除 |
| 10014 | 云存储服务端错误 |
| 10015 | 受理请求被禁用 |
| 10016 | 无权限使用该服务 |
| 10017 | 请求超出范围 |
| 20000 | 请求协议错误 |
| 20001 | 缺少必填参数 |
| 20002 | 请求参数非法 |
| 20003 | 权限不足 |
| 30000 | 服务端错误 |

---

## 1. Geocoding (地理编码)

Convert structured address to coordinates.

**Endpoint**: `GET /v3/geocode/geo`

### Request Parameters

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| address | Yes | Structured address (省+市+区+街道+门牌号) |
| city | No | City name, pinyin, citycode, or adcode |
| batch | No | Batch mode, set to `true` when address contains `\|` separated values (max 10) |
| output | No | JSON or XML (default: JSON) |

### Example

```
GET https://restapi.amap.com/v3/geocode/geo?key=<KEY>&address=温州市鹿城区金融街&city=温州
```

### Response

```json
{
  "status": "1",
  "info": "OK",
  "infocode": "10000",
  "count": "1",
  "geocodes": [
    {
      "formatted_address": "浙江省温州市鹿城区金融街",
      "country": "中国",
      "province": "浙江省",
      "city": "温州市",
      "district": "鹿城区",
      "adcode": "330302",
      "location": "120.6508,28.0189",
      "level": "道路"
    }
  ]
}
```

### Node.js Implementation

```javascript
import axios from 'axios'

async function geocode(address, city = '') {
  const { data } = await axios.get('https://restapi.amap.com/v3/geocode/geo', {
    params: {
      key: process.env.AMAP_API_KEY,
      address,
      city,
      output: 'JSON'
    }
  })
  if (data.status === '1' && data.geocodes.length > 0) {
    const [lng, lat] = data.geocodes[0].location.split(',')
    return { lng: parseFloat(lng), lat: parseFloat(lat), ...data.geocodes[0] }
  }
  throw new Error(data.info || 'Geocoding failed')
}
```

---

## 2. Reverse Geocoding (逆地理编码)

Convert coordinates to structured address.

**Endpoint**: `GET /v3/geocode/regeo`

### Request Parameters

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| location | Yes | `longitude,latitude` (GCJ-02) |
| poitype | No | POI type codes, separated by `\|` |
| radius | No | Search radius 0-3000 meters (default: 1000) |
| extensions | No | `base` (default) or `all` (includes POI info) |
| roadlevel | No | Road level: 0 (all), 1 (main roads only) |
| output | No | JSON or XML |

### Example

```
GET https://restapi.amap.com/v3/geocode/regeo?key=<KEY>&location=120.6508,28.0189&extensions=all
```

### Response (extensions=all)

```json
{
  "status": "1",
  "info": "OK",
  "infocode": "10000",
  "regeocode": {
    "formatted_address": "浙江省温州市鹿城区xxx路xxx号",
    "addressComponent": {
      "country": "中国",
      "province": "浙江省",
      "city": "温州市",
      "citycode": "0577",
      "district": "鹿城区",
      "adcode": "330302",
      "township": "xxx街道",
      "neighborhood": { "name": "xxx小区", "type": "商务住宅;楼宇" },
      "building": { "name": "xxx大厦", "type": "商务住宅;楼宇;商务写字楼" },
      "streetNumber": { "street": "xxx路", "number": "xx号", "location": "120.65,28.02", "direction": "东", "distance": "50.5" }
    },
    "pois": [
      {
        "id": "B0xxx",
        "name": "POI名称",
        "type": "类型",
        "tel": "电话",
        "distance": "100.5",
        "location": "120.65,28.02",
        "address": "地址",
        "businessarea": "商圈"
      }
    ]
  }
}
```

### Node.js Implementation

```javascript
async function reverseGeocode(lng, lat, extensions = 'base') {
  const { data } = await axios.get('https://restapi.amap.com/v3/geocode/regeo', {
    params: {
      key: process.env.AMAP_API_KEY,
      location: `${lng},${lat}`,
      extensions,
      output: 'JSON'
    }
  })
  if (data.status === '1') {
    return data.regeocode
  }
  throw new Error(data.info || 'Reverse geocoding failed')
}
```

---

## 3. Distance Measurement (距离测量)

Calculate distance and duration between origins and destination.

**Endpoint**: `GET /v3/distance`

### Request Parameters

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| origins | Yes | Origin(s): `lng,lat\|lng,lat` (max 100) |
| destination | Yes | Destination: `lng,lat` |
| type | No | 0=直线距离, 1=驾车导航距离(default), 2=公交距离(废弃), 3=步行距离 |

### Example

```
GET https://restapi.amap.com/v3/distance?key=<KEY>&origins=120.6508,28.0189&destination=120.6608,28.0219&type=1
```

### Response

```json
{
  "status": "1",
  "info": "OK",
  "infocode": "10000",
  "count": "1",
  "results": [
    {
      "origin_id": "1",
      "dest_id": "1",
      "distance": "1234",
      "duration": "300"
    }
  ]
}
```

- `distance`: Distance in meters (0 when same location, -1 when unreachable, -2 when no road)
- `duration`: Estimated time in seconds

### Node.js Implementation

```javascript
async function measureDistance(origins, destination, type = 1) {
  const originsStr = Array.isArray(origins)
    ? origins.map(o => `${o.lng},${o.lat}`).join('|')
    : `${origins.lng},${origins.lat}`
  const destStr = `${destination.lng},${destination.lat}`

  const { data } = await axios.get('https://restapi.amap.com/v3/distance', {
    params: {
      key: process.env.AMAP_API_KEY,
      origins: originsStr,
      destination: destStr,
      type
    }
  })
  if (data.status === '1') {
    return data.results.map(r => ({
      distance: parseInt(r.distance),
      duration: parseInt(r.duration)
    }))
  }
  throw new Error(data.info || 'Distance measurement failed')
}
```

---

## 4. IP Location (IP定位)

Determine approximate location based on IP address.

**Endpoint**: `GET /v3/ip`

### Request Parameters

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| ip | No | IP address (defaults to client IP if omitted) |

### Example

```
GET https://restapi.amap.com/v3/ip?key=<KEY>&ip=114.247.50.2
```

### Response

```json
{
  "status": "1",
  "info": "OK",
  "infocode": "10000",
  "province": "浙江省",
  "city": "温州市",
  "adcode": "330300",
  "rectangle": "120.6369,28.0143;120.8055,28.1143"
}
```

- `rectangle`: Bounding box of the IP location area (min_lng,min_lat;max_lng,max_lat)

### Node.js Implementation

```javascript
async function ipLocation(ip = '') {
  const params = { key: process.env.AMAP_API_KEY }
  if (ip) params.ip = ip

  const { data } = await axios.get('https://restapi.amap.com/v3/ip', { params })
  if (data.status === '1') {
    return {
      province: data.province,
      city: data.city,
      adcode: data.adcode,
      rectangle: data.rectangle
    }
  }
  throw new Error(data.info || 'IP location failed')
}
```

---

## 5. Route Planning (路径规划)

### 5.1 Driving Route (驾车路径规划)

**v3 Endpoint**: `GET /v3/direction/driving`
**v5 Endpoint**: `GET /v5/direction/driving`

#### v3 Request Parameters

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| origin | Yes | `lng,lat` (GCJ-02) |
| destination | Yes | `lng,lat` (GCJ-02) |
| strategy | No | 0=速度优先, 1=费用优先, 2=距离优先, 10=避免收费, etc. |

#### v5 Request Parameters

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| origin | Yes | `lng,lat` (GCJ-02) |
| destination | Yes | `lng,lat` (GCJ-02) |
| strategy | No | Strategy code (e.g., 34=推荐) |

#### Example

```
GET https://restapi.amap.com/v5/direction/driving?key=<KEY>&origin=120.6508,28.0189&destination=120.6608,28.0219&strategy=34
```

#### Response (v5)

```json
{
  "status": "1",
  "info": "OK",
  "infocode": "10000",
  "route": {
    "origin": "120.6508,28.0189",
    "destination": "120.6608,28.0219",
    "taxi_cost": "15",
    "paths": [
      {
        "distance": "4390",
        "steps": [
          {
            "instruction": "沿xxx路向东行驶624米",
            "road_name": "xxx路",
            "step_distance": "624"
          }
        ]
      }
    ]
  }
}
```

### 5.2 Walking Route (步行路径规划)

**Endpoint**: `GET /v3/direction/walking`

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| origin | Yes | `lng,lat` |
| destination | Yes | `lng,lat` |

### 5.3 Cycling Route (骑行路径规划)

**v5 Endpoint**: `GET /v5/direction/bicycling`

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| origin | Yes | `lng,lat` |
| destination | Yes | `lng,lat` |

### 5.4 Transit Route (公交路径规划)

**Endpoint**: `GET /v3/direction/transit/integrated`

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| origin | Yes | `lng,lat` |
| destination | Yes | `lng,lat` |
| city | Yes | Origin city code or name |
| cityd | No | Destination city code (for cross-city) |
| strategy | No | 0=最快, 1=最经济, 2=最少换乘, 3=最少步行, 5=不乘地铁 |

### Node.js Implementation (Driving)

```javascript
async function drivingRoute(originLng, originLat, destLng, destLat, strategy = 34) {
  const { data } = await axios.get('https://restapi.amap.com/v5/direction/driving', {
    params: {
      key: process.env.AMAP_API_KEY,
      origin: `${originLng},${originLat}`,
      destination: `${destLng},${destLat}`,
      strategy
    }
  })
  if (data.status === '1' && data.route.paths.length > 0) {
    const path = data.route.paths[0]
    return {
      distance: parseInt(path.distance),
      taxi_cost: parseFloat(data.route.taxi_cost),
      steps: path.steps.map(s => ({
        instruction: s.instruction,
        road: s.road_name,
        distance: parseInt(s.step_distance)
      }))
    }
  }
  throw new Error(data.info || 'Route planning failed')
}
```

---

## 6. District Query (行政区域查询)

**Endpoint**: `GET /v3/config/district`

### Request Parameters

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| keywords | No | District name, citycode, or adcode |
| subdistrict | No | Sub-district level: 0=不返回, 1=返回下一级, 2=返回下两级, 3=返回下三级 |
| page | No | Page number (for subdistrict=2 or 3) |
| offset | No | Items per page (max 20) |
| extensions | No | `base` (default) or `all` (includes center point) |

### Example

```
GET https://restapi.amap.com/v3/config/district?key=<KEY>&keywords=温州&subdistrict=2&extensions=all
```

### Response

```json
{
  "status": "1",
  "districts": [
    {
      "adcode": "330300",
      "name": "温州市",
      "center": "120.699979,28.000572",
      "level": "city",
      "districts": [
        { "adcode": "330302", "name": "鹿城区", "center": "120.655194,28.015447", "level": "district" },
        { "adcode": "330303", "name": "龙湾区", "center": "120.809643,27.933265", "level": "district" }
      ]
    }
  ]
}
```

---

## 7. Weather Query (天气查询)

**Endpoint**: `GET /v3/weather/weatherInfo`

### Request Parameters

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| city | Yes | City adcode |
| extensions | No | `base` (live weather, default) or `all` (forecast) |

### Example

```
GET https://restapi.amap.com/v3/weather/weatherInfo?key=<KEY>&city=330300&extensions=base
```

### Response (base)

```json
{
  "status": "1",
  "lives": [
    {
      "province": "浙江",
      "city": "温州市",
      "adcode": "330300",
      "weather": "晴",
      "temperature": "25",
      "winddirection": "东",
      "windpower": "≤3",
      "humidity": "65",
      "reporttime": "2025-04-30 14:00:00"
    }
  ]
}
```

---

## 8. POI Search (搜索服务)

### 8.1 Keyword Search (关键字搜索)

**Endpoint**: `GET /v3/place/text`

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| keywords | Yes | Search keywords |
| types | No | POI type codes |
| city | No | City name or adcode |
| citylimit | No | `true` to limit results to specified city |
| offset | No | Results per page (max 25) |
| page | No | Page number (max 30, total max 750 results) |

### 8.2 Nearby Search (周边搜索)

**Endpoint**: `GET /v3/place/around`

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| location | Yes | `lng,lat` center point |
| keywords | No | Search keywords |
| types | No | POI type codes |
| radius | No | Search radius in meters (max 50000, default 1000) |
| offset | No | Results per page (max 25) |
| page | No | Page number |

### Node.js Implementation (Nearby Search)

```javascript
async function nearbySearch(lng, lat, keywords = '', radius = 5000) {
  const { data } = await axios.get('https://restapi.amap.com/v3/place/around', {
    params: {
      key: process.env.AMAP_API_KEY,
      location: `${lng},${lat}`,
      keywords,
      radius,
      offset: 25
    }
  })
  if (data.status === '1') {
    return data.pois.map(poi => ({
      name: poi.name,
      address: poi.address,
      type: poi.type,
      location: poi.location,
      distance: poi.distance,
      tel: poi.tel
    }))
  }
  throw new Error(data.info || 'POI search failed')
}
```

---

## 9. Static Map (静态地图)

Generate static map image URL (no API call needed, just URL construction).

**Endpoint**: `GET /v3/staticmap`

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| location | Yes* | Center point `lng,lat` (required if no markers) |
| zoom | No | Zoom level 1-17 (default: 12) |
| size | No | Image size `width*height` (max 1024*1024) |
| markers | No | Marker definitions |
| paths | No | Path/polyline definitions |
| labels | No | Label definitions |
| traffic | No | `1` to show traffic overlay |

### Example

```
https://restapi.amap.com/v3/staticmap?key=<KEY>&location=120.6508,28.0189&zoom=14&size=750*400&markers=mid,0xFF0000,A:120.6508,28.0189
```

---

## 10. Coordinate Conversion (坐标转换)

**Endpoint**: `GET /v3/assistant/coordinate/convert`

| Parameter | Required | Description |
|-----------|----------|-------------|
| key | Yes | API Key |
| locations | Yes | Coordinates `lng,lat\|lng,lat` (max 40) |
| coordsys | Yes | Source: `gps`(WGS-84), `mapbar`, `baidu`(BD-09), `autonavi` |
| output | No | JSON or XML |

### Example

```
GET https://restapi.amap.com/v3/assistant/coordinate/convert?key=<KEY>&locations=116.481499,39.990475&coordsys=gps
```

### Response

```json
{
  "status": "1",
  "info": "OK",
  "locations": "116.487585,39.991754"
}
```

---

## Backend Integration Patterns

### Express Route Proxy

Create a backend proxy to hide API keys and add rate limiting:

```javascript
import express from 'express'
import axios from 'axios'

const router = express.Router()

router.get('/geocode', async (req, res) => {
  try {
    const { address, city } = req.query
    const { data } = await axios.get('https://restapi.amap.com/v3/geocode/geo', {
      params: {
        key: process.env.AMAP_API_KEY,
        address,
        city
      }
    })
    res.json(data)
  } catch (error) {
    res.status(500).json({ error: 'Geocoding service error' })
  }
})

router.get('/reverse-geocode', async (req, res) => {
  try {
    const { lng, lat } = req.query
    const { data } = await axios.get('https://restapi.amap.com/v3/geocode/regeo', {
      params: {
        key: process.env.AMAP_API_KEY,
        location: `${lng},${lat}`
      }
    })
    res.json(data)
  } catch (error) {
    res.status(500).json({ error: 'Reverse geocoding service error' })
  }
})

router.get('/distance', async (req, res) => {
  try {
    const { origins, destination, type } = req.query
    const { data } = await axios.get('https://restapi.amap.com/v3/distance', {
      params: {
        key: process.env.AMAP_API_KEY,
        origins,
        destination,
        type: type || 1
      }
    })
    res.json(data)
  } catch (error) {
    res.status(500).json({ error: 'Distance service error' })
  }
})

export default router
```

### Register Route

In `backend/src/routes/index.js`:

```javascript
import lbsRoutes from './lbsRoutes.js'
router.use('/lbs', lbsRoutes)
```

### Error Handling Middleware

```javascript
class AMapError extends Error {
  constructor(infocode, info) {
    super(info)
    this.infocode = infocode
    this.info = info
  }
}

function handleAMapResponse(data) {
  if (data.status !== '1') {
    throw new AMapError(data.infocode, data.info)
  }
  return data
}
```

### Rate Limiting Considerations

| Service | Free QPS | Daily Free Quota |
|---------|----------|-----------------|
| Geocoding | 5 | 5000 |
| Reverse Geocoding | 5 | 5000 |
| Distance | 5 | 5000 |
| IP Location | 5 | 5000 |
| Driving Route | 5 | 5000 |
| District Query | 5 | 5000 |
| Weather | 5 | 5000 |
| POI Search | 5 | 5000 |
| Coordinate Convert | 5 | 5000 |
| Static Map | 5 | 5000 |

Implement caching for frequently used queries (geocoding, district, weather).

---

## API Quick Reference Table

| Service | Endpoint | Method |
|---------|----------|--------|
| Geocoding | `/v3/geocode/geo` | GET |
| Reverse Geocoding | `/v3/geocode/regeo` | GET |
| Distance | `/v3/distance` | GET |
| IP Location | `/v3/ip` | GET |
| Driving Route (v3) | `/v3/direction/driving` | GET |
| Driving Route (v5) | `/v5/direction/driving` | GET |
| Walking Route | `/v3/direction/walking` | GET |
| Cycling Route | `/v5/direction/bicycling` | GET |
| Transit Route | `/v3/direction/transit/integrated` | GET |
| District Query | `/v3/config/district` | GET |
| Weather | `/v3/weather/weatherInfo` | GET |
| POI Keyword Search | `/v3/place/text` | GET |
| POI Nearby Search | `/v3/place/around` | GET |
| POI Polygon Search | `/v3/place/polygon` | GET |
| POI Detail | `/v3/place/detail` | GET |
| Static Map | `/v3/staticmap` | GET |
| Coordinate Convert | `/v3/assistant/coordinate/convert` | GET |

## Official Documentation

- API Overview: https://lbs.amap.com/api/webservice/guide/api/georegeo
- Geocoding: https://lbs.amap.com/api/webservice/guide/api/georegeo
- Route Planning: https://lbs.amap.com/api/webservice/guide/api/direction
- Distance: https://lbs.amap.com/api/webservice/guide/api/distance
- IP Location: https://lbs.amap.com/api/webservice/guide/api/ipconfig
- District: https://lbs.amap.com/api/webservice/guide/api/district
- Weather: https://lbs.amap.com/api/webservice/guide/api/weatherinfo
- POI Search: https://lbs.amap.com/api/webservice/guide/api/search
- Static Map: https://lbs.amap.com/api/webservice/guide/api/staticmaps
- Coordinate Convert: https://lbs.amap.com/api/webservice/guide/api/convert
