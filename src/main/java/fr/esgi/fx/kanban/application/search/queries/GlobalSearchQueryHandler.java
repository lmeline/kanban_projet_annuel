package fr.esgi.fx.kanban.application.search.queries;

import fr.esgi.fx.kanban.application.search.ports.GlobalSearchQueryRepository;
import fr.esgi.fx.kanban.application.search.readmodels.GlobalSearchResults;
import fr.esgi.fx.kanban.application.search.readmodels.SearchBoardResult;
import fr.esgi.fx.kanban.application.search.readmodels.SearchTaskResult;
import fr.esgi.fx.kanban.application.shared.queries.QueryHandler;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public final class GlobalSearchQueryHandler implements QueryHandler<GlobalSearchQuery, GlobalSearchResults> {

    private final GlobalSearchQueryRepository repository;
    private static final int SNIPPET_LENGTH = 100;
    private static final int TOTAL_LIMIT = 5;

    public GlobalSearchQueryHandler(GlobalSearchQueryRepository repository) {
        this.repository = Objects.requireNonNull(repository);
    }

    @Override
    public GlobalSearchResults handle(GlobalSearchQuery query) {
        GlobalSearchResults rawResults = repository.search(query.searchTerm());
        String term = query.searchTerm();

        // Highlight boards
        List<SearchBoardResult> enhancedBoards = rawResults.boards().stream()
                .map(board -> new SearchBoardResult(
                        board.id(),
                        highlight(board.title(), term),
                        board.color()
                ))
                .collect(Collectors.toList());

        // Highlight and snippet tasks
        List<SearchTaskResult> enhancedTasks = rawResults.tasks().stream()
                .map(task -> new SearchTaskResult(
                        task.id(),
                        highlight(task.title(), term),
                        extractSnippet(task.snippet(), term),
                        task.boardId(),
                        task.boardTitle()
                ))
                .collect(Collectors.toList());

        // Limit to TOTAL_LIMIT elements total, priority to boards if needed? 
        // Or just the first 5 of the combined list.
        // Let's keep it simple: take first 5 from boards, if less than 5, fill with tasks.
        
        List<SearchBoardResult> limitedBoards = enhancedBoards.stream()
                .limit(TOTAL_LIMIT)
                .collect(Collectors.toList());
        
        int remaining = TOTAL_LIMIT - limitedBoards.size();
        
        List<SearchTaskResult> limitedTasks = enhancedTasks.stream()
                .limit(remaining)
                .collect(Collectors.toList());

        return new GlobalSearchResults(limitedBoards, limitedTasks);
    }

    private String highlight(String text, String term) {
        if (text == null || term == null || term.isEmpty()) return text;
        String escaped = escapeHtml(text);
        return escaped.replaceAll("(?i)(" + java.util.regex.Pattern.quote(term) + ")", "<mark>$1</mark>");
    }

    private String escapeHtml(String text) {
        if (text == null) return null;
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }

    private String extractSnippet(String content, String term) {
        if (content == null || content.isEmpty()) return "";
        
        // Strip HTML tags for the snippet
        String plainText = content.replaceAll("<[^>]*>", " ");
        
        String lowerContent = plainText.toLowerCase();
        String lowerTerm = term.toLowerCase();
        int index = lowerContent.indexOf(lowerTerm);

        if (index == -1) {
            return truncate(plainText, SNIPPET_LENGTH);
        }

        int start = Math.max(0, index - SNIPPET_LENGTH / 2);
        int end = Math.min(plainText.length(), start + SNIPPET_LENGTH);
        
        String snippet = plainText.substring(start, end);
        if (start > 0) snippet = "..." + snippet;
        if (end < plainText.length()) snippet = snippet + "...";

        return highlight(snippet, term);
    }

    private String truncate(String text, int length) {
        if (text.length() <= length) return text;
        return text.substring(0, length) + "...";
    }
}
