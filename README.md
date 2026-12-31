# Dad, Kids and AI: the code

I'm learning how AI works by building tiny versions of it in Java, and explaining each one to my kids.
This is the code behind the videos on **@dadkidsandai** (YouTube and Instagram).

## Chapter 1: the program that cut Dad in half

AI doesn't read whole words. It cuts them into pieces first. The part that does the cutting is called a **tokeniser**.

This one learns where to cut by counting:

1. Split every word into letters.
2. Count which two pieces sit next to each other most often.
3. Join that pair, everywhere.
4. Count again, and repeat until no pair appears twice.

That's the whole idea. It's called **byte pair encoding**, and the tokenisers behind the GPT models use the same idea on a huge amount of text.

### What it does to Dad

Give it this text:

```
dad had bad dadbod play playing staging stage staggering stag stagging
```

and watch the word `dad`:

```
Round 3:  [d, a, d]
Round 4:  [d, ad]
Round 7:  [dad]
```

In round 4, `a` and `d` get joined, because they sit together in dad, had, bad and dadbod. Dad is cut in half. In round 7 he's put back together.

It also finds `ing` by itself, in round 6. Nobody taught it any grammar.

### Run it

You need Java 16 or newer. From this folder:

```bash
java src/com/akash/ai/tokenizer/TokenizerFindNeighbour.java
```

### Try this

- Change the text to your own words. What does it join first?
- Repeat one word 20 times. What changes?
- Remove the "stop when a pair appears only once" check. What goes wrong?

## Chapter 3: which words are alike?

A word is known by the company it keeps. `LoveThyNeighbour` counts which words appear near each other, so every word gets a "card" of numbers. Then it compares the cards with **cosine similarity**: 1 means the same company, 0 means nothing in common.

It reads 12 short lines of Little Red Riding Hood, and this is what it makes of the wolf:

```
Word: wolf
Top 5 similar words:
  grandma    0.73
  girl       0.61
  ...
```

It has never seen a wolf or a grandma. But they both lay in bed, had ears and wore a nightcap, so it thinks they're alike. The wolf fooled the computer too.

### Try this

- Change `WINDOW_LENGTH` from 5 to 1. Who is the wolf most like now?
- Add a line to the story that tells the wolf and grandma apart. How far does the score drop?

## Chapter 4: guess the next word

`WhatComesNext` counts which word came straight after each word, then writes a story one word at a time.

- **Always take the most likely word:** it gets stuck. `Once upon a time in a time in a time in`
- **Pick from a hat**, where a word seen twice gets two tickets: it's different every time. `Once upon a forest lived with her mother on one side`

It can also make things up. From the wolf story it wrote `The wolf had small ears`. The story says the wolf had **big** ears. It only looks back one word, so it forgot who it was talking about.

### Run them

You need Java 22 or newer, as each program uses more than one file. From this folder:

```bash
java src/com/akash/ai/story/LoveThyNeighbour.java
java src/com/akash/ai/story/WhatComesNext.java
```

On Java 21, compile them first:

```bash
javac -d out src/com/akash/ai/story/*.java
java -cp out com.akash.ai.story.WhatComesNext
```

## Coming next

- [ ] Chapter 2: give every piece a number
- [ ] Chapter 5: attention
- [ ] Chapter 6: why AI makes things up

I'm learning as I go, so if you spot a mistake, please open an issue.
