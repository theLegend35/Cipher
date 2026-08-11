# Cipher

Java cipher toolbox I put together while messing around with classic encryption schemes.

Supports:

- **Caesar** — shift every letter by n
- **Vigenere** — repeating keyword shift
- **Atbash** — alphabet flipped (A↔Z)
- **Affine** — `(ax + b) mod 26`
- **Baconian** — letters ↔ 5-character `a`/`b` groups

## Run

```bash
javac Cipher.java
java Cipher
```

It prints a few encode/decode checks first, then drops you into a small prompt.

### Examples

```
Caesar 1
Hello
e
-> Ifmmp

Vigenere KEY
Rijvs
d
-> Hello
```

## Notes

- Affine's `a` has to be coprime with 26 or decryption won't work.
- Baconian decode ignores spaces and anything that isn't `a` or `b`.

Made by Dhruv Vinesh.
