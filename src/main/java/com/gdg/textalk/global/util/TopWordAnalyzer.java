package com.gdg.textalk.global.util;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public final class TopWordAnalyzer {

    private static final Pattern TOKEN =
            Pattern.compile("[가-힣]{2,}");

    private static final List<String> JOSA = Arrays.asList(
            "으로써", "로부터", "에서는", "에게서", "이라고", "라고는",
            "에서", "에게", "한테", "으로", "로서", "로써", "이나", "하고",
            "처럼", "만큼", "까지", "부터", "보다", "마다", "조차", "라도",
            "이란", "이든", "커녕",
            "은", "는", "이", "가", "을", "를", "의", "에", "와", "과",
            "도", "만", "로", "야", "랑", "든"
    );

    private static final Set<String> STOPWORDS = Set.of(
            "그리고", "그래서", "하지만", "그러나", "그런데", "그러면", "그러니까",
            "때문", "또한", "그것", "이것", "저것", "여기", "거기", "저기",
            "우리", "너희", "자신", "정도", "경우", "사람", "내용", "생각",
            "이렇게", "저렇게", "그렇게", "어떻게", "무엇", "모든", "매우",
            "같은", "다른", "있는", "없는", "되는", "하는", "이런", "저런",
            "그런", "통해", "위해", "대해", "관해", "다시", "먼저", "지금",
            "때문이다", "때문에", "것이다", "것입니다",
            "있습니다", "없습니다", "합니다", "됩니다",
            "생각합니다", "생각한다", "있다", "없다",
            "한다", "된다", "것은", "것이",
            "따라서", "예를", "들어"
    );

    private TopWordAnalyzer() {
    }

    public record WordCount(
            String word,
            int count
    ) {
    }

    // 기존 단일 최빈 단어 조회 기능 유지
    public static String findTopWord(List<String> texts) {

        return findTopWords(texts, 1)
                .stream()
                .findFirst()
                .map(WordCount::word)
                .orElse(null);
    }

    // 사용 빈도 상위 단어 조회
    public static List<WordCount> findTopWords(
            List<String> texts,
            int limit
    ) {

        if (texts == null || texts.isEmpty() || limit <= 0) {
            return List.of();
        }

        Map<String, Integer> counts = new HashMap<>();

        for (String text : texts) {

            if (text == null || text.isBlank()) {
                continue;
            }

            TOKEN.matcher(text).results()
                    .map(result -> normalize(result.group()))
                    .filter(word -> word.length() >= 2)
                    .filter(word -> !STOPWORDS.contains(word))
                    .forEach(word ->
                            counts.merge(word, 1, Integer::sum)
                    );
        }

        return counts.entrySet()
                .stream()
                .map(entry -> new WordCount(
                        entry.getKey(),
                        entry.getValue()
                ))
                .sorted(
                        Comparator.comparingInt(WordCount::count)
                                .reversed()
                                .thenComparing(WordCount::word)
                )
                .limit(limit)
                .toList();
    }

    private static String normalize(String word) {

        for (String josa : JOSA) {

            if (word.length() - josa.length() >= 2
                    && word.endsWith(josa)) {

                return word.substring(
                        0,
                        word.length() - josa.length()
                );
            }
        }

        return word;
    }
}
