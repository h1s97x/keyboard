package com.zenkit.keyboard.domain

/** 内置离线英文词表：按常用程度排序，供英文联想、拼写纠错与 9 键（T9）英文候选使用。 */
object EnglishDictionary {
    val words: List<String> = listOf(
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "it",
        "for", "not", "on", "with", "he", "as", "you", "do", "at", "this",
        "but", "his", "by", "from", "they", "we", "say", "her", "she", "or",
        "an", "will", "my", "one", "all", "would", "there", "their", "what", "so",
        "up", "out", "if", "about", "who", "get", "which", "go", "me", "when",
        "make", "can", "like", "time", "no", "just", "him", "know", "take", "people",
        "into", "year", "your", "good", "some", "could", "them", "see", "other", "than",
        "then", "now", "look", "only", "come", "its", "over", "think", "also", "back",
        "after", "use", "two", "how", "our", "work", "first", "well", "way", "even",
        "new", "want", "because", "any", "these", "give", "day", "most", "us", "is",
        "are", "was", "were", "been", "has", "had", "did", "does", "am", "being",
        "hello", "hi", "hey", "ok", "okay", "yes", "maybe", "sorry", "please", "thanks",
        "thank", "welcome", "goodbye", "bye", "morning", "afternoon", "evening", "night", "today", "tomorrow",
        "yesterday", "week", "month", "monday", "tuesday", "wednesday", "thursday", "friday", "saturday", "sunday",
        "january", "february", "march", "april", "may", "june", "july", "august", "september", "october",
        "november", "december", "spring", "summer", "autumn", "winter", "world", "life", "home", "family",
        "friend", "friends", "school", "student", "teacher", "class", "study", "learn", "english", "chinese",
        "computer", "keyboard", "phone", "mobile", "message", "email", "internet", "website", "software", "android",
        "music", "video", "photo", "camera", "game", "movie", "book", "read", "write", "word",
        "help", "need", "feel", "try", "call", "talk", "speak", "listen", "watch", "find",
        "keep", "leave", "start", "stop", "open", "close", "buy", "pay", "send", "receive",
        "eat", "drink", "sleep", "walk", "run", "play", "love", "hate", "hope", "wish",
        "happy", "sad", "angry", "tired", "hungry", "thirsty", "busy", "free", "ready", "sure",
        "great", "nice", "fine", "bad", "better", "best", "worse", "worst", "big", "small",
        "long", "short", "high", "low", "fast", "slow", "hot", "cold", "warm", "cool",
        "new", "old", "young", "early", "late", "right", "wrong", "easy", "hard", "important",
        "different", "same", "many", "much", "more", "less", "little", "few", "every", "each",
        "here", "there", "where", "why", "who", "whose", "whom", "which", "while", "before",
        "during", "between", "under", "above", "behind", "inside", "outside", "around", "through", "without",
        "again", "always", "never", "often", "sometimes", "usually", "soon", "already", "still", "yet",
        "really", "very", "quite", "too", "enough", "almost", "together", "alone", "maybe", "perhaps",
        "place", "city", "country", "street", "road", "car", "bus", "train", "plane", "hotel",
        "restaurant", "shop", "store", "market", "money", "price", "cheap", "expensive", "weather", "rain",
        "snow", "wind", "sun", "cloud", "water", "fire", "food", "rice", "bread", "milk",
        "coffee", "tea", "juice", "apple", "banana", "orange", "water", "meat", "fish", "egg",
        "breakfast", "lunch", "dinner", "office", "meeting", "project", "plan", "report", "problem", "question",
        "answer", "idea", "reason", "result", "change", "check", "test", "try", "done", "finish",
        "please", "excuse", "pardon", "congratulations", "birthday", "holiday", "weekend", "party", "gift", "present",
        "happy", "luck", "lucky", "success", "successful", "health", "healthy", "strong", "weak", "quiet",
        "beautiful", "pretty", "cute", "funny", "interesting", "boring", "exciting", "amazing", "wonderful", "perfect",
        "hello", "goodnight", "goodbye", "welcome", "sorry", "please", "thanks",
    ).distinct()

    val t9Index: Map<String, List<String>> by lazy {
        val map = LinkedHashMap<String, ArrayList<String>>()
        for (word in words) {
            val code = PinyinEngine.t9Code(word)
            map.getOrPut(code) { ArrayList() }.add(word)
        }
        map
    }
}
