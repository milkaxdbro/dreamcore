package ru.etc1337.api.render.font.entry;

import ru.etc1337.api.render.font.glyph.Glyph;

public record DrawEntry(float atX, float atY, int color, Glyph toDraw) {
}
