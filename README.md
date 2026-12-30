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

## Coming next

- [ ] Chapter 2: give every piece a number
- [ ] Chapter 3: which words are alike?
- [ ] Chapter 4: guess the next word
- [ ] Chapter 5: attention
- [ ] Chapter 6: why AI makes things up

I'm learning as I go, so if you spot a mistake, please open an issue.
