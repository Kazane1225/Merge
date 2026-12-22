package com.merge.merge_backend.repository;

import com.merge.merge_backend.entity.Article;
import com.merge.merge_backend.service.ArticleService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 検索条件を実際のDB(H2)に流して確認する。
 * リポジトリをモックするテストでは、クエリの条件の誤りを検出できないため。
 */
@SpringBootTest
@Transactional
class ArticleSearchTest {

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private ArticleService articleService;

    @Test
    void search_findsArticlesByTitleOrBodyIgnoringCase() {
        save("title-hit", "Learning SPRING", "nothing here", false);
        save("body-hit", "Other", "about spring boot", false);
        save("no-hit", "Other", "nothing here", false);

        assertThat(searchUrls("spring")).containsExactlyInAnyOrder("title-hit", "body-hit");
    }

    @Test
    void search_excludesDeletedArticleMatchingTitle() {
        save("deleted", "Spring guide", "nothing here", true);

        assertThat(searchUrls("spring")).isEmpty();
    }

    @Test
    void search_excludesDeletedArticleMatchingBody() {
        save("deleted", "Other", "about spring boot", true);

        assertThat(searchUrls("spring")).isEmpty();
    }

    @Test
    void search_excludesArticleAfterDeleteArticle() {
        Article article = save("to-delete", "Spring guide", "about spring boot", false);
        assertThat(searchUrls("spring")).containsExactly("to-delete");

        articleService.deleteArticle(article.getId());

        assertThat(searchUrls("spring")).isEmpty();
    }

    private List<String> searchUrls(String keyword) {
        return articleService.searchArticles(keyword, "rel", "all").stream().map(Article::getUrl).toList();
    }

    private Article save(String url, String title, String body, boolean deleted) {
        Article article = new Article();
        article.setUrl(url);
        article.setTitle(title);
        article.setRenderedBody(body);
        article.setDeleteFlg(deleted);
        return articleRepository.saveAndFlush(article);
    }
}
