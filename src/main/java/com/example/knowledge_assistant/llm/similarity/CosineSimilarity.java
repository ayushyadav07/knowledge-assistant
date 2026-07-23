package com.example.knowledge_assistant.llm.similarity;

import java.util.List;

public final class CosineSimilarity {

    private CosineSimilarity() {
    }

    public static double calculate(float[] left,
                                   float[] right) {

        double dot = 0;

        double leftNorm = 0;

        double rightNorm = 0;

        for (int index = 0; index < left.length; index++) {

            dot += left[index] * right[index];

            leftNorm += left[index] * left[index];

            rightNorm += right[index] * right[index];

        }

        return dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));

    }

}