# ReChorded brand guide

ReChorded is a music player that treats your phone like a cassette. The brand borrows from 1950s diners and jukeboxes: deep teal, warm cream and one spot of coral.

This guide covers color, type, logo, icons, motion and wording. It sets no layout rules on purpose: grids, spacing, corner radius, screen structure and component shapes are decided in code.

## The three rules

1. **Teal and cream do the work.** One is the background, the other is the text. Swap them for dark mode.
2. **Coral marks one thing per screen.** Usually that is play. If two things are coral, neither stands out.
3. **The reels are the signature.** Use them for the logo, for playback and for loading, not as wallpaper.

## Color

### Brand colors

These never change between themes.

| Token | Light | Dark | Use |
|---|---|---|---|
| `teal` | `#163F47` | `#163F47` | Brand dark. Fixed in both themes: logo, app icon, glyphs on coral. |
| `cream` | `#F4E9D0` | `#F4E9D0` | Brand light. Fixed in both themes: reels and lettering on teal. |
| `coral` | `#F08A6C` | `#F08A6C` | Brand accent. Fixed in both themes: the hub dot, the play button. |
| `mint` | `#9CCFC1` | `#9CCFC1` | Supporting color. Tags, charts, empty states. Text on it is teal. |
| `butter` | `#F2C879` | `#F2C879` | Supporting color. Highlights, favorites. Text on it is teal. |

Teal, cream and coral are the brand. Mint and butter support them and never replace coral.

### Theme colors

Use these in code. They switch with the theme.

| Token | Light | Dark | Use |
|---|---|---|---|
| `bg` | `#F4E9D0` | `#163F47` | App background. |
| `surface` | `#FBF5E7` | `#1E4D56` | Anything that sits above the background: cards, sheets, menus. |
| `surface-sunken` | `#E9DCBE` | `#0F2F36` | Anything set into the background: inputs, progress tracks. |
| `text` | `#163F47` | `#F4E9D0` | Main text and icons, on bg and both surfaces. |
| `text-muted` | `#48605F` | `#B4C8C3` | Artist names, times, captions. On bg and both surfaces. |
| `line` | `#CFC09C` | `#35636B` | Decorative dividers only, not control borders. |
| `border` | `#6F7F79` | `#8CABA8` | Borders people need to see: inputs, checkboxes. |
| `accent` | `#F08A6C` | `#F08A6C` | Fill of the one main action on a screen. Put on-accent on top. |
| `on-accent` | `#163F47` | `#163F47` | Text and icons on accent. |
| `accent-strong` | `#A8401F` | `#F9AD94` | Orange-family text, links, progress fills and small icons on bg and surfaces. |
| `inverse` | `#163F47` | `#F4E9D0` | A block in the opposite color, such as a toast. |
| `on-inverse` | `#F4E9D0` | `#163F47` | Text and icons on inverse. |
| `focus` | `#163F47` | `#F4E9D0` | Keyboard focus ring. |
| `success` | `#2B6139` | `#A6DBA9` | Success text and icons. Always with words or an icon. |
| `warning` | `#785000` | `#F2C879` | Warning text and icons. Always with words or an icon. |
| `error` | `#9C1F33` | `#FFB3BC` | Error text and icons. Always with words or an icon. |

### Pairs to use

| Pair | Contrast | Good for |
|---|---|---|
| `teal` on `cream` | 9.5:1 | All text |
| `cream` on `teal` | 9.5:1 | All text |
| `teal` on `coral` | 4.7:1 | Buttons, play icon |
| `coral` on `teal` | 4.7:1 | Text, icons, progress |
| `accent-strong` on `bg`, light | 5.1:1 | Links, progress |

### Pairs to avoid

- **`coral` on `cream`** is only 2.0:1. Use `accent-strong` for text, links and progress in light mode.
- **`cream` on `coral`** has the same problem. Text on coral is always teal.
- Don't use pure black or pure white. They break the aged look.
- Don't show an error in coral. Use `error` with an icon or words.

### Over album art

Album art brings its own colors. Keep controls in teal and cream, and put a solid or nearly solid teal or cream layer behind any text that sits on a cover.

## Type

| Font | Weights | Job |
|---|---|---|
| **Outfit** | 500 | Names and titles: screens, songs, albums |
| **Figtree** | 400, 600 | Everything else: lists, buttons, settings, messages |

- Outfit matches the round letters of the logo. Keep it at 22px and up, and tighten letter spacing slightly (-0.01 to -0.02em).
- Set `font-variant-numeric: tabular-nums` on playback times so the digits don't jump.
- Use sentence case: "Recently played", not "Recently Played". No all-caps.
- The sizes in the type styles are a starting scale in rem. Change them as your screens need, but keep captions at 13px or larger.
- Both fonts are free under the SIL Open Font License. The included files cover Latin letters; load the full versions from Google Fonts for other scripts.

## Logo

The mark is two reels joined by one line of tape. There is no cassette body: in the app icon, the tile is the cassette.

- **On cream:** teal mark and lettering, coral hub.
- **On teal:** cream mark and lettering, coral hub.
- **One color:** all teal or all cream, for stamps, notification icons and prints.
- **App icon:** the teal tile is the main icon. The coral tile is an alternate.

Leave clear space around the logo equal to the small reel. Below 24px tall, use the mark without the name.

Don't rotate the mark, flip it, stack the reels upright (it turns into a 9), recolor the hub, or add shadows, gradients or outlines. Write the name as "ReChorded", with a capital R and C.

## Icons

- Solid, simple shapes with slightly rounded corners, to match the filled reels. For play, pause and skip, always use filled icons.
- Icons take the color of the text beside them. Only the main action sits on coral.
- Use one icon family throughout. Phosphor (Fill) or Material Symbols Rounded (filled) both suit the mark.
- No emoji as icons.

## Motion

- Reels turn at a steady speed while music plays, and stop when it pauses. Constant speed, no bounce.
- As a track plays, the full reel can shrink while the other grows, like real tape.
- Other movement is short and quiet: about 150 to 250ms, easing out.
- When the system asks for reduced motion, keep the reels still and let the progress bar show playback.

## Texture and pictures

- Flat color first. The vintage feel comes from the palette, not from fake scratches, wood grain or sepia filters.
- Draw illustrations from circles and straight lines, in brand colors.
- Show album art as it is. Don't tint it.

## Words

Plain, warm and short. Music words are welcome when they stay clear.

| Say | Not |
|---|---|
| Nothing queued yet. Add a song to start the tape. | Queue is empty! |
| Can't find this file. It may have moved. | Error 404: resource unavailable |
| Delete this playlist? The songs stay in your library. | Are you sure? |

Explain the action first and add the charm second. Never be playful about lost files or errors.

## Left open

Spacing, grid, breakpoints, corner radius, shadows, navigation and component design are not brand decisions here. Any layout is on brand if it follows the color, type and logo rules above.
