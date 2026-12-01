package darkbum.saltymod.util;

import com.github.bsideup.jabel.Desugar;

@Desugar
public record RemovedRecipe<R>(int index, R recipe) {}
