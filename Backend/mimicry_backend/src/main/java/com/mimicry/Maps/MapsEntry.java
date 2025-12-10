package com.mimicry.Maps;

public class MapsEntry {
    /**
     * This in theory would server as a one-time entry system where
     * we hardcode the maps into the repository. This can also server as
     * the MapsController class, or that can be implemented elsewhere.
     */

    /*
    The general structure of the hard code:
    setName(name)
    setBitMapCodes(JSON list)
        Setting the codes might be the worst thing to hardcode and implement
        so this may change a little
     */

    /*
    LOADING A NEW MAP:
    log("Loading new map...")
    Fetch the bitmap code via a random number related to id (1-4) and communicate via websocket
        Websocket end will give the GameEngine the right bitmap codes derived from the
        database
    On success (a success comes back from websocket):
        log("{name} map loaded!
    On failure:
        log("Map failed to load!" + error message)
     */

    /*
    DELOAD A MAP (?)
    This is only if needed for the draw functions.
    If the GameEngine needs a function to call to undraw the canvas or clear it, this
    can be a place for the communication of such but it isn't needed.
     */


}
