---
title: "SnowScene"
layout: single
classes:
  - wide
---

Build a holiday scene in Java: pictures, falling snow, animation and music.
Your code goes in **`MyScene.java`**, inside `build()`.

```java
public class MyScene extends SnowScene {
    public void build() {
        openScene();
        setBackground("aurora");
        addGround();

        ChristmasTree tree = new ChristmasTree();
        tree.draw(100, 300);

        SnowStorm snow = new SnowStorm();
        snow.start();

        Song song = new Song("E E E4 | E E E4 | E G C. D16 | E2");
        song.loop(4);
    }
}
```

**Setup:** Put all the `.java` files in your project's `src` folder. Put the `media` folder in the project itself, next to `src`, not inside it. Run `MyScene` to see your scene. Run `Demo` to see a showcase of what's possible. Run `Gallery` to browse every picture.

**The window** is 900 wide and 600 tall. **(0, 0) is the top-left corner.** x goes right and y goes **down**.

```
(0,0) ─────────────── x ──────────────▶ (900,0)
  │
  y
  │
  ▼
(0,600)                                (900,600)
```

---

## Scene commands

| Command | What it does |
|---|---|
| `openScene()` | Opens the window. |
| `setBackground("navy")` | Sets the background to a colour, a gradient (`"night"`, `"sunset"`, `"day"`) or a picture (`"aurora"`). |
| `addGround()` / `addGround("green")` | Adds snowy hills along the bottom. |
| `addText("Hi!", x, y)` | Writes white words at (x, y). It returns a `Text` you can change later. |
| `addText("Hi!", x, y, size, "red")` | The same, with a size and colour. |
| `pause(500)` | Waits 500 milliseconds. Use it in loops to make animation. |
| `random(1, 10)` | Gives a random whole number from 1 to 10. |
| `saveImage("me.png")` | Saves a screenshot of your scene. |
| `clearScene()` | Removes everything except the background. |

**Colours:** white, black, red, green, darkgreen, blue, navy, darkblue, sky, lightblue, purple, pink, orange, yellow, gold, silver, gray, brown, snow, midnight. You can also use a hex code such as `"#ff8800"`.

## Pictures

```java
Picture p = new Picture("penguin");   // any name from the gallery below
p.draw(200, 300);
```

The names `ChristmasTree`, `Dog`, `Reindeer`, `Snowman`, `Present`, `Star` and `Santa` are shortcuts: `new Dog()` is the same as `new Picture("dog")`. Some of them can do extra things, listed further down.

| Command | What it does |
|---|---|
| `draw(x, y)` | Puts the picture on the scene with its top-left corner at (x, y). |
| `moveTo(x, y)` / `moveBy(dx, dy)` | Jumps there right away. |
| `glideTo(x, y, ms)` / `glideBy(dx, dy, ms)` | Slides there smoothly over `ms` milliseconds. Several glides happen one after another, and your program keeps running while they do. |
| `jump()` | Makes a quick hop. |
| `setSize(150)` | Makes it 150 pixels wide (all pictures start at 100). |
| `flip()` | Mirrors it so it faces the other way. Most animals start facing left. |
| `wobble()` `bob()` `spin()` `pulse()` | Keeps it moving on its own. |
| `stopAnimating()` | Stops wobble, bob, spin and pulse. |
| `say("Hi!")` | Shows a speech bubble for 2 seconds. |
| `hide()` / `show()` / `remove()` | Hides it, shows it again, or removes it. |
| `getX()` `getY()` `getWidth()` `isMoving()` | Asks where it is, how big it is, or whether it's still gliding. |

**Extras:**

| Picture | Extra command | What it does |
|---|---|---|
| `ChristmasTree` | `lightsOn()` / `lightsOff()` | Turns its twinkling lights on or off. |
| `Dog` | `bark()` | Says "Woof!" and hops. |
| `Reindeer` | `fly()` | Bobs across the sky and off the right edge. |
| `Santa` | `hoHoHo()` | Says "Ho ho ho!" and wobbles. |

## Text

`Text t = addText("Score: 0", 20, 40);` gives you a `Text`. It has `setText("Score: 5")`, `setColor("red")`, `setSize(50)`, `moveTo(x, y)`, `hide()` and `show()`.

## Snow

```java
SnowStorm snow = new SnowStorm();
snow.start();
snow.setStrength(500);   // 0 = no snow, 100 = default, 1500 = blizzard
snow.setWind(-60);       // negative blows left, positive blows right
snow.stop();             // no new snow; what's already falling keeps falling
```

## Music

```java
Song melody = new Song("E E E4 | E E E4 | E G C. D16 | E2");
melody.setInstrument("bells");
melody.loop(4);
```

### How to write notes

| You write | Meaning |
|---|---|
| `C D E F G A B` | Notes. Use **CAPITAL** letters. Notes are in the middle octave unless you mark them. |
| `C#` `Bb` | Sharp or flat. |
| `C'` `C''` | Up one octave, or up two. |
| `C,` `C,,` | Down one octave, or down two. |
| `E` | **No number means an eighth note** (short). |
| `E4` | Quarter note. Other lengths: `1` whole, `2` half, `4` quarter, `8` eighth, `16` sixteenth. |
| `E4.` | Dotted, so it lasts 1½ times as long. |
| `R` `R4` | Rest (silence), using the same length rules. |
| `[CEG]2` | A chord: notes played together. |
| `\|` | Bar line. It does nothing and just makes your song easier to read. |

### Song commands

| Command | What it does |
|---|---|
| `play()` | Plays once. Your program **keeps going** while it plays. |
| `loop(4)` / `loopForever()` | Plays it 4 times, or forever. |
| `playAndWait()` | Plays once and waits until it's done. |
| `stop()` | Stops the song. |
| `setTempo(160)` | Sets the speed in beats per minute (default 120). |
| `setInstrument("tuba")` | Changes the sound (see the list below). |
| `setVolume(50)` | Sets the volume from 0 to 100. |
| `transpose(5)` | Shifts every note up 5 half steps (use negative numbers to go down). |
| `Song.playTogether(a, b, c)` | Starts several songs at the same moment. |

**Instruments:** piano, bells, musicbox, celesta, glockenspiel, xylophone, organ, strings, violin, cello, harp, choir, flute, panflute, whistle, clarinet, sax, trumpet, trombone, tuba, frenchhorn, guitar, electricguitar, bass, banjo, kalimba, steeldrum, synth, and **sleighbells**. Sleighbells ignores the note letters, so you can write `X4 X4 X8 X8 X4` to make a rhythm.

**Several songs at once:** every song has its own instrument, so you can make a band:

```java
Song tune = new Song("G E E4 | F D D4 | C D E F | G G G4");
Song bass = new Song("C,2 | G,,2 | C,2 | C,2");
bass.setInstrument("tuba");
Song.playTogether(tune, bass);
```

### Starter songs

These are the first 4 measures of some songs you might know. Copy one, then finish it, speed it up, or change the instrument. The ones marked 3/4 are in waltz time.

```java
// Jingle Bells
Song jingle = new Song("E4 E4 E2 | E4 E4 E2 | E4 G4 C4. D | E1");

// Deck the Halls
Song deck = new Song("G4. F E4 D4 | C4 D4 E4 C4 | D E F D E4. D | C4 B,4 C2");

// We Wish You a Merry Christmas  (3/4 -- try setTempo(180))
Song wish = new Song("G,4 | C4 C D C B, | A,4 A,4 A,4 | D4 D E D C | B,4 G,4 G,4");

// O Christmas Tree  (3/4)
Song tree = new Song("G, | C8. C16 C4. D | E8. E16 E4. E | D E F4 B,4 | D4 C4 R4");

// Sleigh bells to go with any of them
Song bells = new Song("X4 X4 X4 X4");
bells.setInstrument("sleighbells");
```

---

## Picture gallery

Type the name in quotes, for example `new Picture("polarbear")`. You can add your own: drop a `.png` (with a see-through background) or a `.jpg` into the `media` folder, and its file name becomes the picture name.

| | | | | | |
|:-:|:-:|:-:|:-:|:-:|:-:|
|<img src="media/angel.png" width="64"><br>`"angel"`|<img src="media/balloon.png" width="64"><br>`"balloon"`|<img src="media/bell.png" width="64"><br>`"bell"`|<img src="media/cake.png" width="64"><br>`"cake"`|<img src="media/candle.png" width="64"><br>`"candle"`|<img src="media/cat.png" width="64"><br>`"cat"`|
|<img src="media/church.png" width="64"><br>`"church"`|<img src="media/cloud.png" width="64"><br>`"cloud"`|<img src="media/cocoa.png" width="64"><br>`"cocoa"`|<img src="media/cookie.png" width="64"><br>`"cookie"`|<img src="media/dinosaur.png" width="64"><br>`"dinosaur"`|<img src="media/dog.png" width="64"><br>`"dog"`|
|<img src="media/drum.png" width="64"><br>`"drum"`|<img src="media/elf.png" width="64"><br>`"elf"`|<img src="media/fireworks.png" width="64"><br>`"fireworks"`|<img src="media/fox.png" width="64"><br>`"fox"`|<img src="media/ghost.png" width="64"><br>`"ghost"`|<img src="media/glowstar.png" width="64"><br>`"glowstar"`|
|<img src="media/hedgehog.png" width="64"><br>`"hedgehog"`|<img src="media/house.png" width="64"><br>`"house"`|<img src="media/lollipop.png" width="64"><br>`"lollipop"`|<img src="media/mittens.png" width="64"><br>`"mittens"`|<img src="media/moon.png" width="64"><br>`"moon"`|<img src="media/moonface.png" width="64"><br>`"moonface"`|
|<img src="media/mountain.png" width="64"><br>`"mountain"`|<img src="media/mrsclaus.png" width="64"><br>`"mrsclaus"`|<img src="media/music.png" width="64"><br>`"music"`|<img src="media/owl.png" width="64"><br>`"owl"`|<img src="media/penguin.png" width="64"><br>`"penguin"`|<img src="media/pine.png" width="64"><br>`"pine"`|
|<img src="media/polarbear.png" width="64"><br>`"polarbear"`|<img src="media/present.png" width="64"><br>`"present"`|<img src="media/puppy.png" width="64"><br>`"puppy"`|<img src="media/rabbit.png" width="64"><br>`"rabbit"`|<img src="media/reindeer.png" width="64"><br>`"reindeer"`|<img src="media/ribbon.png" width="64"><br>`"ribbon"`|
|<img src="media/rocket.png" width="64"><br>`"rocket"`|<img src="media/santa.png" width="64"><br>`"santa"`|<img src="media/scarf.png" width="64"><br>`"scarf"`|<img src="media/skate.png" width="64"><br>`"skate"`|<img src="media/skier.png" width="64"><br>`"skier"`|<img src="media/sled.png" width="64"><br>`"sled"`|
|<img src="media/sloth.png" width="64"><br>`"sloth"`|<img src="media/snowflake.png" width="64"><br>`"snowflake"`|<img src="media/snowman.png" width="64"><br>`"snowman"`|<img src="media/snowmansnow.png" width="64"><br>`"snowmansnow"`|<img src="media/sparkles.png" width="64"><br>`"sparkles"`|<img src="media/squirrel.png" width="64"><br>`"squirrel"`|
|<img src="media/star.png" width="64"><br>`"star"`|<img src="media/train.png" width="64"><br>`"train"`|<img src="media/tree.png" width="64"><br>`"tree"`|<img src="media/trumpet.png" width="64"><br>`"trumpet"`|<img src="media/ufo.png" width="64"><br>`"ufo"`|<img src="media/unicorn.png" width="64"><br>`"unicorn"`|

## Backgrounds

Use these with `setBackground("name")`. Any picture works as a background, but these are wide.

| | | |
|:-:|:-:|:-:|
|<img src="media/alps.jpg" width="240"><br>`"alps"`|<img src="media/aurora.jpg" width="240"><br>`"aurora"`|<img src="media/creek.jpg" width="240"><br>`"creek"`|
|<img src="media/oldtown.jpg" width="240"><br>`"oldtown"`|<img src="media/skitown.jpg" width="240"><br>`"skitown"`|<img src="media/snowfield.jpg" width="240"><br>`"snowfield"`|
|<img src="media/wonderland.jpg" width="240"><br>`"wonderland"`| | |

---

## Challenge ideas

**These are just ideas.** Make whatever scene you want. If one of these sparks something, go for it, and if you invent your own, even better.

- **Reindeer parade:** use a `for` loop to make 10 reindeer, and send them across the sky one after another.
- **Forest:** a loop that plants 20 trees at random spots and random sizes. Draw the far-away (small, high-up) ones first.
- **Blizzard:** snow that gets stronger and stronger, then stops. Can you make the wind change direction?
- **Countdown:** a `Text` that counts down from 10 to "Merry Christmas!", with something happening at zero.
- **Dog chase:** a dog chases a cat across the screen and back. Remember `flip()` when they turn around!
- **Band:** a melody, a bass line and sleigh bells playing together.
- **Key change:** loop a song, calling `transpose(1)` each time so it climbs higher and higher.
- **Night to day:** a series of backgrounds with a `pause` between each.
- **Starry sky:** 50 tiny stars at random positions, each one pulsing.
- **Your own story:** a short animated holiday "movie" with a beginning, middle and end.

*Pictures: Noto Emoji (Apache 2.0). Backgrounds: public domain / CC0. See CREDITS.txt.*
