# android remote
app for android to control the spotify 

# cases
- [x] readme - create readme with instruction how to setup env on local linux
- [x] source - current selected song or podcast in spotify will be managed
- [x] info - show what the spotify plays artist / track / if possible the time where we are within track
    - [x] style the info
        - [x] show the artist and the track at the top of the app, each on its own line, in the same bigger pixel font
        - [x] show the playback status in the exact middle, as a circle 30% of the screen width: play icon when stopped, pixels on the edge of the circle when playing
        - [x] show the current time at the bottom of the app, above the instruction text, with a big space above it and the total time next to it
        - [x] 95s game look: rasterized pixel font and blocky icons
- [x] app styling - do not show the basic android menu on the top of the app, app should be dark themed 
- [x] play/pause - touch to toggle play/pause
- [x] playing animation - when playing the icon pixels go one by one to the edge of a big circle and rotate clockwise, each pixel with a different speed and color; when pause is detected they move one by one back to the icon
- [x] keep - keep the app open do not sleep when it is opened
- [ ] back - swipe left to rewind -5s << 
- [ ] forward - swipe right to forward +5s >>  


# tech
kotlin and limit dependences to minumum,
prefer current jvm, kotlin, prefer to run in console..

# instructions
keep code simple use pony tail if aproppriate
limit verbosity of responses and explain thinkgs or write readme in asd-ste100 at least from 80%
start with empty android app and add functionality for each case with separate commits
if working on the caseses mark when something was done [x] or it needs answear [?] or [d] when removed


