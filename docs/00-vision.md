# Vision — ProMeteo
**In one sentence:** an Italy-only weather app, modelled on meteoam.it, that takes forecasts from high-resolution official models (ICON-2I for today to +2 days, ECMWF beyond) and the current state from real observations (DPC radar, METAR, ARPA stations), for people tired of weather apps that are wrong even on the next hours, now that official Italian data is open.

## Problem
- Popular weather apps miss short-range forecasts (same day, next hours, +1/+2 days), even the best ones lately.
- They often show "no rain" while it is raining outside: current conditions do not follow reality.
- Many rely on coarse global models or generic aggregators; Open-Meteo is explicitly not used as a source.
- meteoam.it (Aeronautica Militare) is trusted for short range and follows reality, but it is the model to match, not a data source (no public API).

## Users
| Who | Need | Where and how used |
|---|---|---|
| The author, friends and family (first audience) | Reliable "is it raining now / will it rain in the next hours" and day planning | Phone, several times a day, at home and on the move |
| General Italian public | Same, through a public release (store / public web) | Phone and desktop browser |

## Typical use
- Know whether it rains now and whether rain arrives in the next hours.
- Plan today, tomorrow and the day after hour by hour.
- Watch the animated map: radar rain, satellite clouds, cloud type.
- Receive alerts: rain arriving at a saved place, official weather warnings.

## Success criteria
- When the DPC radar sees rain on the user's position, the app says "raining" within 10 minutes of the radar image time.
- Over a 30-day comparison, today/tomorrow forecasts score better than a reference app (e.g. 3BMeteo) on rain yes/no per hour at the user's places.
- The app opens and shows the weather for the current position in under 2 seconds.
- Running cost: 0 €/month.

## What it is not
- Not a worldwide app: Italy only.
- Not a long-range product: no forecasts beyond 7–10 days, no seasonal outlooks.
