# Requirements
Priority: **I** essential · **U** useful · **R** deferrable (after v1).
"Position" = GPS position or a selected place. Times are Europe/Rome. Sources: see [decisions](decisions.md) and [stack](02-stack.md).

## Current conditions
| ID | Requirement | Priority | Acceptance criterion (verifiable) | Phase |
|---|---|---|---|---|
| R-01 | "Raining now / not raining" with intensity (none, light, moderate, heavy, very heavy) at the position, fusing DPC radar and stations | I | Given a radar SRI frame with ≥ 0.1 mm/h over the position's pixel, the app shows "raining" with the intensity class within 10 min of the frame time | 1 |
| R-02 | Radar vs station conflict rule: the radar decides whether it rains, the nearest station gives the numbers; when only one source sees rain the app shows "possible light rain" | I | Fixture: radar rain + dry station → "raining"; radar dry + station rain → "possible light rain"; both dry → "not raining" | 2 |
| R-03 | Nearest station values: temperature, wind (speed, gust, direction), humidity, with station name, distance and observation time | I | For a fixture position, shows the closest station with data < 90 min old, its distance in km and the obs time | 2 |
| R-04 | Lightning near the position (DPC LTG product): count and distance of the nearest strike in the last 30 min | I | Fixture with a strike 8 km away → "Lightning 8 km, 12 min ago" | 5 |
| R-05 | UV index and air quality index at the position, with the source | I | Shows UV (0–11+) and AQI class with source name and time for any Italian position | 6 |

## Nowcast (0–2 h)
| ID | Requirement | Priority | Acceptance criterion (verifiable) | Phase |
|---|---|---|---|---|
| R-06 | Minute-by-minute rain chart for the next 90–120 min, from radar extrapolation blended into the model | I | Chart shows ≥ 90 min ahead in ≤ 5-min steps, labelled with the radar frame time | 3 |
| R-07 | Plain sentence summarising the nowcast ("Rain in 20 min, lasting about 40 min", "No rain in the next 2 hours") | I | Fixture nowcast series → exact expected sentence (table-driven test) | 3 |
| R-08 | Direction and speed of moving rain/storm cells | I | On the map, cells with motion show an arrow and speed in km/h; fixture with known shift → direction within ±20° | 3 |

## Forecast
| ID | Requirement | Priority | Acceptance criterion (verifiable) | Phase |
|---|---|---|---|---|
| R-09 | Hourly forecast to +72 h from ICON-2I: sky, rain mm and probability, temperature, wind | I | Shows ≥ 72 hourly rows from the latest available run, with the run time | 2 |
| R-10 | Daily forecast to 7–10 days from ECMWF open data: min/max, sky, rain mm and probability, wind | I | Shows ≥ 7 days; days 4+ labelled as ECMWF | 2 |
| R-11 | Forecast reliability (high/medium/low) per day, from ensemble spread | I | Each day carries a reliability label; fixture spreads map to the documented thresholds | 2 |
| R-12 | Extra details: sunrise, sunset, UV forecast, humidity, pressure | I | Daily view shows sunrise/sunset (±2 min of a reference) and hourly humidity/pressure | 2 |
| R-52 | Feels-like temperature and fog/visibility (forecast, and observed visibility from METAR where available) | I | Hourly rows show feels-like °C; fog hours flagged when forecast visibility < 1 km | 2 |
| R-53 | Hail probability (DPC radar POH) and heat-stress level derived from forecast temperature and humidity, with a link to the Ministry of Health bulletins | U | Fixture POH > threshold → hail warning on the place; fixture T/RH series → documented heat level 0–3 | 9 |
| R-13 | Smooth handover from nowcast to model in the first hours (observations override the model in the first 2 h) | I | For hour +0 and +1, rain yes/no follows the nowcast when the radar is fresh | 3 |

## Special forecasts
| ID | Requirement | Priority | Acceptance criterion (verifiable) | Phase |
|---|---|---|---|---|
| R-14 | Sea: wave height and direction, sea wind, gale warnings for Italian seas | I | For a coastal place, shows wave height (m) and sea wind for the next 72 h, and active gale warnings | 6 |
| R-15 | Mountain: snowfall, snow level, freezing level | I | For a place > 800 m or on request, shows hourly snow cm, snow level and freezing level (m) | 6 |
| R-16 | Aviation: METAR/TAF of Italian airports, raw and decoded in plain Italian | I | Given a raw METAR fixture, the decoded text matches the expected Italian sentence | 6 |
| R-17 | Pollen forecast | I | Shows pollen level per main family for the position with the source | 6 |

## Map
| ID | Requirement | Priority | Acceptance criterion (verifiable) | Phase |
|---|---|---|---|---|
| R-18 | Animated radar rain: past 2 h and next 1–2 h, with timeline | I | Timeline covers −120…+60 min at 5-min steps; frame time shown | 3 |
| R-19 | Animated satellite clouds (Meteosat MTG) | I | Last ≥ 3 h of frames over Italy, frame time shown | 5 |
| R-20 | Cloud type layer (low, mid, high, cumulonimbus/convective) | I | Legend with the 4 classes; layer has a source and time | 5 |
| R-21 | Model forecast maps with hourly slider: rain, temperature, wind, clouds | I | Slider over the ICON-2I range; each variable renders for every hour | 5 |
| R-22 | Real-time lightning layer | I | Strikes of the last 30 min, aged by colour | 5 |
| R-23 | Official warnings coloured by zone (DPC alert zones) | I | Today/tomorrow DPC zones coloured green/yellow/orange/red from the bulletin | 5 |
| R-24 | Animated wind particles | I | Particle layer driven by the model wind field of the selected hour | 5 |
| R-25 | Observed station values on the map (temperature, rain) | I | Station markers show value and obs time; stale (> 90 min) stations are hidden | 5 |

## Notifications
| ID | Requirement | Priority | Acceptance criterion (verifiable) | Phase |
|---|---|---|---|---|
| R-26 | "Rain arriving" for the position and saved places: default when the nowcast predicts rain (even light) within 30 min; at most one notification per rain episode | I | Fixture series: one notification at the first trigger, none while the episode lasts, a new one after ≥ 60 min dry | 4 |
| R-27 | Official warnings (DPC, regional) for saved places | I | A new yellow+ warning covering a saved place triggers one notification per warning and day | 5 |
| R-28 | Storm or lightning nearby (default: strikes within 15 km) | I | Fixture strike at 10 km → one notification; another at 12 km within 30 min → none | 4 |
| R-29 | Morning summary of the day (default 07:00) | I | Sent once a day at the chosen time with today's rain/temperature summary | 4 |
| R-30 | Personal thresholds and quiet hours for every notification type | I | With quiet hours 23–07, no notification is delivered in that window (official red warnings excepted) | 4 |

## Places
| ID | Requirement | Priority | Acceptance criterion (verifiable) | Phase |
|---|---|---|---|---|
| R-31 | Current GPS position | I | With permission, the home shows the weather of the device position | 1 |
| R-32 | Search Italian municipalities and localities (ISTAT list + localities) | I | "Castel" returns Italian matches in < 300 ms; no foreign places | 1 |
| R-33 | Favourite places | I | Add, rename, reorder, remove; persisted across restarts | 1 |
| R-34 | Home-screen widget | I | Widget shows rain now, temperature and next-hours summary for a chosen place, refreshed ≤ 30 min | 4 |
| R-35 | Lock-screen presence: optional ongoing notification with current conditions; lock-screen widget only on Android versions/devices that support it | I | With the option on, the ongoing notification shows rain now + temperature and refreshes ≤ 30 min; on a supporting device the widget can be placed on the lock screen | 4 |
| R-36 | Outside Italy: message "ProMeteo covers Italy only" and an invitation to search a place; Italian areas without radar coverage use stations + model and say so | I | Position in Nice → message + search; fixture position in a radar gap → "radar coverage poor here" | 1 |

## Transparency and community
| ID | Requirement | Priority | Acceptance criterion (verifiable) | Phase |
|---|---|---|---|---|
| R-37 | Source and time of every datum ("Radar DPC 14:35", "ICON-2I run 00 UTC") | I | Every value on screen has a source label reachable in one tap | 1 |
| R-38 | Verification for the user's places: yesterday's hourly rain yes/no vs radar, temperature vs station | I | Shows hit rate (%) for yesterday and the last 30 days per place | 7 |
| R-39 | Model comparison ICON-2I vs ECMWF on one chart | I | Hourly chart with both models for the overlapping range | 7 |
| R-40 | Anonymous user reports "raining here", shown on the map for 1 h, never change the computed current state; anti-spam limit | I | A report appears on the map, disappears after 60 min; > N reports/hour from one device are refused | 7 |

## Settings, accessibility, first run, errors
| ID | Requirement | Priority | Acceptance criterion (verifiable) | Phase |
|---|---|---|---|---|
| R-41 | Light/dark theme following the system | I | Switching system theme switches the app | 8 |
| R-42 | Units: °C; km/h, m/s or knots; mm | I | Each unit change applies to every screen and widget | 2 |
| R-43 | Italian-only interface | I | All strings in Italian; no English UI strings (lint check) | 1 |
| R-44 | Accessibility: screen reader labels, text scaling, colour-blind-safe palettes | I | Automated a11y check passes; radar palette readable under deuteranopia simulation | 8 |
| R-45 | Guided first run: explains location and notification permissions, picks the first place | I | Fresh install → onboarding → home with a place, without crash if permissions denied | 4 |
| R-46 | Works without GPS (search only) | I | With location denied, every feature works on a searched place | 1 |
| R-47 | Short explanations of terms (reliability, snow level, warning colours…) | I | Each technical term has an info tap with ≤ 2 sentences | 7 |
| R-48 | Offline: last saved data shown with its age | I | Airplane mode → last data with "updated 2 h ago" | 1 |
| R-49 | Stale source notice: radar older than 15 min → "radar not updated" banner; older than 60 min → current state from stations + model, stated | I | Fixture radar age 20 min → banner; 70 min → fallback label | 1 |
| R-54 | Archive of past days for the user's places: rain fallen and min/max temperature, from observations kept day by day | U | After N days of use, each place shows N daily rows of observed rain and temperature | 9 |
| R-51 | Smartwatch app (Wear OS / Apple Watch) | R | Shows rain now and next hours for the position | after v1 |
| R-50 | No account: everything on the device, no login | I | No sign-in screen exists; user data never leaves the device except anonymous reports and push registration | 1 |

## Non-functional requirements
| ID | Requirement | Measure |
|---|---|---|
| NFR-01 | Fast start | Weather of the current position shown < 2 s from launch on a mid-range phone with warm cache |
| NFR-02 | Freshness | "Raining now" reflects a radar frame ≤ 10 min old when DPC is up |
| NFR-03 | Running cost | 0 €/month at the expected audience |
| NFR-04 | Licences | Every data source credited as its licence requires (e.g. Radar-DPC CC BY-SA, ECMWF CC-BY-4.0) |

## Out of scope
- Worldwide coverage — Italy only (see vision).
- Forecasts beyond 10 days, seasonal outlooks.
- Open-Meteo API as a data source.
- User accounts and login.
- English UI (Italian only).
- Android Auto / car integration.
- Phones without Google Play Services.
- iPhone release in v1 (code base ready, release needs a paid Apple account).
- Google Play Store distribution in v1 (zero one-off budget).
- Sharing a forecast or the map (not chosen).
