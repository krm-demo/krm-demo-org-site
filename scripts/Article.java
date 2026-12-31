import org.apache.commons.text.StringEscapeUtils;
import org.krmdemo.thtool.helpers.MarkdownHelper;
import org.krmdemo.thtool.helpers.PathHistory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * An article page of the site, for the template site/article.html (th-tool, as {@code cu.article}).
 *
 * <p>scripts/build.sh writes a stub {@code build/pages/<name>[.<lang>].html.th} for every docs/*.md, which includes
 * site/article.html; the template asks {@link #page} for the pieces of the page by the stub's name. The Markdown is
 * turned into HTML by th-tool's own {@link MarkdownHelper}; the formulas (KaTeX) and the code (highlight.js) are drawn
 * by scripts/node-render.js, one Node process per page.
 *
 * <p>What the Markdown may contain, beyond the usual:
 * <ul>
 *   <li>Language: taken from the file name (chebyshev.ru.md: "ru"); without a suffix the article is English. The other
 *       docs/&lt;name&gt;.&lt;lang&gt;.md files are its translations; each page gets a switcher for them.</li>
 *   <li>Sections: a heading that starts with a number ("## 3. Title", "### 1.4 Title") gets the id "s3" / "s1-4",
 *       the same in every language. Link to it from any article as [§1.4](chebyshev.en.md#s1-4); the ".md" becomes
 *       ".html" on the site, and on GitHub the same link opens the Markdown file.</li>
 *   <li>Math: $...$ (inline) and $$...$$ (display), drawn here with KaTeX, so the page needs only its stylesheet. A
 *       formula KaTeX cannot parse stops the build. Without Node or KaTeX the browser draws the formulas.</li>
 *   <li>Code: fenced blocks with a language (```python) are highlighted with highlight.js, if it is installed.</li>
 *   <li>Prompts for AI chats: a fenced block ```prompt; site.js wraps its lines and adds a button that copies it.</li>
 *   <li>Proofs and long listings: &lt;details markdown="1"&gt;&lt;summary&gt;Proof&lt;/summary&gt; (a blank line)
 *       ... &lt;/details&gt;.</li>
 *   <li>Technologies: link the first mention of every library, tool or platform to its official page and mark it:
 *       [Jackson](https://github.com/FasterXML/jackson){: .tech} for libraries, platforms and products,
 *       [jq](https://jqlang.org/){: .cmd} for command-line tools. Links that leave the site open in a new tab.</li>
 *   <li>Figures: ![description](figures/name.svg) on its own line, followed by a caption paragraph. The SVG is drawn
 *       into the page, so that it takes the colours of the current skin (see scripts/Figures.java).</li>
 *   <li>Animations: in a &lt;details markdown="1"&gt;, two &lt;video class="anim anim-light|anim-dark" src="projects/..."
 *       muted loop playsinline preload="none"&gt;, one for the light skins and one for the dark one; site.js
 *       plays the visible one while the toggle is open, a tap pauses it. Below them a caption and a krm-demo.org link for GitHub.</li>
 *   <li>A set of animations: neighbouring animation toggles whose videos also carry the class anim-set; site.js shows
 *       them as tabs, or side by side in a window 1500px or wider. The part of each summary after ":" names its tab.</li>
 * </ul>
 */
public final class Article {

    static final String REPO_URL = "https://github.com/krm-demo/krm-demo-org-site";
    /** Canonical and hreflang links name the live site, also in the preview: search engines index krm-demo.org. */
    static final String SITE_URL = "https://krm-demo.org/";
    /** The picture of a shared link (Open Graph), 1280x640: the site icon. */
    static final String PREVIEW_IMAGE = SITE_URL + "brand/icon-krm-demo-square-1280x640.png";
    static final Path DOCS = Path.of("docs");
    static final Map<String, String> LANG_NAMES = Map.of("en", "English", "ru", "Русский");
    static final Map<String, Map<String, String>> UI = Map.of(
        "en", Map.of("home", "Home", "section", "The Collection", "versions", "Read in", "contents", "Contents",
            "anchor", "Link to this section", "related", "Read next"),
        "ru", Map.of("home", "Главная", "section", "Запасники", "versions", "Читать на", "contents", "Содержание",
            "anchor", "Ссылка на этот раздел", "related", "Читайте дальше"));
    static final List<String> REFERENCE_HEADINGS = List.of("references", "литература", "источники");

    /** Math already drawn: only the stylesheet (copied into dist/vendor/katex by scripts/build.sh). */
    static final String MATH_HEAD_STATIC = "    <link rel=\"stylesheet\" href=\"vendor/katex/katex.min.css\">\n";
    /** Without KaTeX where the site is built: the browser draws the formulas. */
    static final String MATH_HEAD_BROWSER = """
            <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/katex@0.16.47/dist/katex.min.css">
            <script defer src="https://cdn.jsdelivr.net/npm/katex@0.16.47/dist/katex.min.js"></script>
            <script defer src="https://cdn.jsdelivr.net/npm/katex@0.16.47/dist/contrib/auto-render.min.js"
                    onload="renderMathInElement(document.querySelector('main'), {delimiters: [
                        {left: '$$', right: '$$', display: true}, {left: '$', right: '$', display: false}],
                        throwOnError: false});"></script>
        """.indent(4).replace("\n    \n", "\n");

    private static final ObjectMapper JSON = new ObjectMapper();
    /** A formula; group 4 is the punctuation right after an inline one, kept on the same line with it. */
    private static final Pattern MATH = Pattern.compile("<div class=\"math display\">(.*?)</div>"
        + "|<span class=\"math (inline|display)\">(.*?)</span>([.,;:!?)»”]*)", Pattern.DOTALL);
    /** An inline formula of at most so many characters, or one in \displaystyle, never breaks across lines. */
    private static final int WHOLE_FORMULA = 20;
    private static final Pattern CODE = Pattern.compile(
        "<pre><code(?: class=\"language-([\\w+-]+)\")?>(.*?)</code></pre>", Pattern.DOTALL);
    private static final Pattern HEADING = Pattern.compile("<h([1-6])(?: id=\"[^\"]*\")?>(.*?)</h\\1>", Pattern.DOTALL);

    private Article() {
    }

    /**
     * @param stub the stub being rendered: build/pages/&lt;name&gt;[.&lt;lang&gt;].html.th
     * @return the pieces of the page, ready to print: lang, title, description, head (canonical, alternates, {@link #searchHead}, math),
     *     source, section, home, switcher, dates, body, toc, layoutClass, tip (the links to the tips page and the resume, {@link #tipLink}),
     *     back (only on the tips page: where its link at the top may lead, {@link #tipBack})
     */
    public static Map<String, Object> page(File stub) {
        String base = stub.getName().replaceFirst("\\.html(\\.th)?$", "");
        Path src = DOCS.resolve(base + ".md");
        Matcher nl = Pattern.compile("(.*)\\.([a-z]{2})").matcher(base);
        String name = nl.matches() ? nl.group(1) : base;
        String lang = nl.matches() ? nl.group(2) : "en";
        Map<String, String> ui = UI.getOrDefault(lang, UI.get("en"));
        String text = read(src);

        Matcher t = Pattern.compile("^# (.+)$", Pattern.MULTILINE).matcher(text);
        if (!t.find()) {
            throw new IllegalStateException(src + ": no title (# ...)");
        }
        String title = t.group(1).strip().replaceAll("\\$([^$]+)\\$", "$1").replaceAll("`([^`]+)`", "$1");

        // th-tool's md turns a link to an article (x.md, no folder) into x.html; a link into a folder
        // (projects/x/summary.md) is a file of the site and stays as it is
        String body = new MarkdownHelper().html(text)
            .replace("<details markdown=\"1\">", "<details>")
            .replaceAll("<a href=\"([^\"]*)\" class=\"([^\"]*)\"", "<a class=\"$2\" href=\"$1\"");
        // quotes in text as they are (&quot; only inside attributes)
        body = Pattern.compile(">([^<]*)<").matcher(body)
            .replaceAll(m -> Matcher.quoteReplacement(">" + m.group(1).replace("&quot;", "\"") + "<"));
        Rendered r = render(body, src);
        body = r.html;

        // headings: ids as before (numbered "s3", "references", else a slug), a "#" link, the contents of h2 and h3
        List<String[]> toc = new ArrayList<>();          // {level, id, inner HTML}
        TreeSet<String> used = new TreeSet<>();
        body = HEADING.matcher(body).replaceAll(m -> {
            int level = Integer.parseInt(m.group(1));
            String inner = m.group(2);
            if (level == 1) {
                return Matcher.quoteReplacement("<h1>" + inner + "</h1>");
            }
            String id = unique(sectionId(StringEscapeUtils.unescapeHtml4(inner.replaceAll("<[^>]+>", ""))), used);
            if (level <= 3) {
                toc.add(new String[]{String.valueOf(level), id, inner});
            }
            return Matcher.quoteReplacement("<h" + level + " id=\"" + id + "\">" + inner + "<a class=\"anchor\" href=\"#"
                + id + "\"" + both(lang, "title", "anchor") + ">#</a></h" + level + ">");
        });
        // no contents for a short page (a teaser, a page of links): with fewer than three headings it only gets in the way
        String tocList = toc.size() < 3 ? "" : tocList(toc);

        body = inlineFigures(body);
        body = body.replace("<table>", "<div class=\"table-wrap\"><table>").replace("</table>", "</table></div>");
        // links to the site's own pages are written as https://krm-demo.org/<path> (they work on GitHub too);
        // on the site they are relative, so the preview stays in the preview
        // (a short link of llms.txt, https://krm-demo.org/?cities=…, belongs to the home page)
        body = body.replaceAll("href=\"https://krm-demo\\.org/(\\?[^\"]*)\"", "href=\"./$1\"")
            .replaceAll("href=\"https://krm-demo\\.org/([^\"#][^\"]*)\"", "href=\"$1\"");
        body += privateMore(name, lang);
        body = privateLinks(body, lang);
        body = Pattern.compile("<a\\s[^>]*>").matcher(body).replaceAll(m -> Matcher.quoteReplacement(external(m.group())));

        // the first paragraph, without markup, as the description
        Matcher first = Pattern.compile("<p>(.*?)</p>", Pattern.DOTALL).matcher(body);
        String plain = first.find() ? first.group(1).replaceAll("<[^>]+>", "") : "";
        plain = StringEscapeUtils.unescapeHtml4(plain).replaceAll("\\s+", " ").strip();
        if (plain.length() > 200) {
            plain = plain.substring(0, 200);
            plain = plain.substring(0, Math.max(0, plain.lastIndexOf(' ')));
        }
        // what search engines and link previews show: "search" of the profile, else the heading and the first paragraph
        Path profilePath = DOCS.resolve(name + ".json");
        JsonNode search = (Files.isRegularFile(profilePath) ? readJson(profilePath) : JSON.missingNode())
            .path("search").path(lang);
        String heading = StringEscapeUtils.unescapeHtml4(title);
        String searchTitle = search.path("title").asString(heading);
        String description = search.path("description").asString(plain);

        // translations: docs/<name>.<lang>.md next to this one
        List<String> langs = new ArrayList<>();
        try (Stream<Path> files = Files.list(DOCS)) {
            files.map(p -> p.getFileName().toString()).filter(f -> f.matches(Pattern.quote(name) + "\\.[a-z]{2}\\.md"))
                .map(f -> f.substring(name.length() + 1, name.length() + 3)).sorted().forEach(langs::add);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        StringBuilder switcher = new StringBuilder();
        StringBuilder alternates = new StringBuilder();
        if (langs.size() > 1) {
            StringBuilder items = new StringBuilder();
            for (String code : langs) {
                String label = code.toUpperCase(Locale.ROOT);
                String full = LANG_NAMES.getOrDefault(code, code);
                items.append(code.equals(lang)
                    ? "<span class=\"lang-badge active\" lang=\"" + code + "\" title=\"" + full + "\">" + label + "</span>"
                    : "<a class=\"lang-badge\" href=\"" + name + "." + code + ".html\" hreflang=\"" + code + "\" lang=\""
                        + code + "\" title=\"" + full + "\">" + label + "</a>");
                alternates.append("    <link rel=\"alternate\" hreflang=\"").append(code).append("\" href=\"")
                    .append(SITE_URL).append(name).append('.').append(code).append(".html\">\n");
            }
            String def = langs.contains("en") ? "en" : langs.get(0);
            alternates.append("    <link rel=\"alternate\" hreflang=\"x-default\" href=\"").append(SITE_URL).append(name)
                .append('.').append(def).append(".html\">\n");
            switcher.append("<span class=\"lang-switch\" title=\"").append(ui.get("versions")).append("\">")
                .append(items).append("</span>");
        }
        // the resume before its release: only on the preview, and search engines are asked to pass it by
        String head = name.equals(RESUME_PAGE) && !resumeLive() ? "    <meta name=\"robots\" content=\"noindex\">\n" + alternates
            : "    <link rel=\"canonical\" href=\"" + SITE_URL + base + ".html\">\n" + alternates
            + searchHead(name, lang, SITE_URL + base + ".html", heading, searchTitle, description)
            + (r.formulas == 0 ? "" : r.mathInBrowser ? MATH_HEAD_BROWSER : MATH_HEAD_STATIC);

        if (name.equals(TIPS_PAGE)) {
            int h2 = body.indexOf("<h2");
            String form = tipForm(lang);
            body = h2 < 0 ? body + form : body.substring(0, h2) + form + body.substring(h2);
        }
        String tocHtml = "";
        if (!tocList.isEmpty()) {
            // narrow screens: a collapsed copy after the title and its note; wide screens: the side column
            String inline = "<details class=\"toc-inline\"><summary" + both(lang, "text", "contents") + ">" + ui.get("contents")
                + "</summary>" + tocList
                + "</details>";
            body = Pattern.compile("(<h1>.*?</h1>\\s*(?:(?:<div class=\"(?:place|portrait)\">.*?</div>\\s*)+<p>.*?</p>\\s*)?<p>.*?</p>)", Pattern.DOTALL).matcher(body)
                .replaceFirst(m -> Matcher.quoteReplacement(m.group(1) + "\n" + inline));
            tocHtml = "    <nav class=\"toc\"" + both(lang, "label", "contents") + ">\n"
                + "        <details open><summary" + both(lang, "text", "contents") + ">" + ui.get("contents") + "</summary>"
                + tocList + "</details>\n"
                + "    </nav>\n";
        }

        Map<String, Object> page = new LinkedHashMap<>();
        page.put("lang", lang);
        page.put("title", escape(searchTitle));
        page.put("description", escape(description));
        page.put("head", head);
        page.put("source", "docs/" + base + ".md");
        page.put("section", ui.get("section"));
        page.put("sectionEn", UI.get("en").get("section"));
        page.put("sectionRu", UI.get("ru").get("section"));
        page.put("home", ui.get("home"));
        page.put("homeEn", UI.get("en").get("home"));
        page.put("homeRu", UI.get("ru").get("home"));
        page.put("onlyIn", langs.size() > 1 ? "" : onlyIn(lang));
        page.put("switcher", switcher.toString());
        page.put("dates", dates(name, lang, REPO_URL + "/blob/main/docs/" + base + ".md"));
        page.put("body", body);
        page.put("toc", tocHtml);
        page.put("layoutClass", (tocList.isEmpty() ? " no-toc" : "") + (name.equals(RESUME_PAGE) ? " resume" : ""));
        page.put("related", related(name, lang));
        page.put("tip", tipLink(name, lang));
        page.put("back", name.equals(TIPS_PAGE) ? tipBack() : null);
        return page;
    }

    // ---------------------------------------------------------------------------------- search and previews ---

    /**
     * Open Graph tags (the preview of a shared link) and schema.org data (JSON-LD: what the page is, its language and
     * dates). The author is "krm-demo": no personal name on the site, except on the resume, whose heading is that name.
     */
    static String searchHead(String name, String lang, String url, String heading, String title, String description) {
        ObjectNode ld = JSON.createObjectNode();
        ld.put("@context", "https://schema.org").put("@type", name.equals(TIPS_PAGE) ? "WebPage"
            : name.equals(RESUME_PAGE) ? "ProfilePage" : "Article");
        if (name.equals(RESUME_PAGE)) {
            ld.putObject("mainEntity").put("@type", "Person").put("name", heading).put("url", url);
        }
        ld.put("headline", heading);
        if (!title.equals(heading)) {
            ld.put("alternativeHeadline", title);
        }
        ld.put("description", description).put("inLanguage", lang).put("url", url).put("mainEntityOfPage", url);
        PathHistory git = PathHistory.of(new File("."), "v", "docs/" + name + "{.json,.md,.*.md}");
        PathHistory text = PathHistory.of(new File("."), "v", "docs/" + name + "{.md,.*.md}");
        if (git.isKnown() && git.tag() != null) {
            ld.put("datePublished", iso(git.tagged()));
            if (text.isKnown() && text.last().isAfter(git.tagged())) {
                ld.put("dateModified", iso(text.last()));
            }
        }
        for (String role : List.of("author", "publisher")) {
            ld.putObject(role).put("@type", "Organization").put("name", "krm-demo").put("url", SITE_URL);
        }
        StringBuilder sb = new StringBuilder();
        Map<String, String> og = new LinkedHashMap<>();
        og.put("type", name.equals(TIPS_PAGE) ? "website" : name.equals(RESUME_PAGE) ? "profile" : "article");
        og.put("site_name", "krm-demo");
        og.put("title", title);
        og.put("description", description);
        og.put("url", url);
        og.put("image", PREVIEW_IMAGE);
        og.put("locale", pick(lang, "en_US", "ru_RU"));
        og.forEach((k, v) -> sb.append("    <meta property=\"og:").append(k).append("\" content=\"").append(escape(v))
            .append("\">\n"));
        // "<" escaped, so that no text can close the script element
        return sb.append("    <script type=\"application/ld+json\">").append(ld.toString().replace("<", "\\u003c"))
            .append("</script>\n").toString();
    }

    /**
     * "Read next" under the article: the articles that "related" of its profile names, each in this language if it has
     * it, linked by the search title, which says what the page is about.
     */
    static String related(String name, String lang) {
        Path profilePath = DOCS.resolve(name + ".json");
        JsonNode ids = Files.isRegularFile(profilePath) ? readJson(profilePath).path("related") : JSON.missingNode();
        StringBuilder items = new StringBuilder();
        for (JsonNode id : ids) {
            Path other = DOCS.resolve(id.asString() + ".json");
            if (id.asString().equals(name) || !Files.isRegularFile(other)) {
                throw new IllegalStateException(profilePath + ": related '" + id.asString() + "' is not another article");
            }
            JsonNode p = readJson(other);
            List<String> langs = new ArrayList<>();
            p.path("languages").forEach(l -> langs.add(l.asString()));
            String l = langs.contains(lang) ? lang : langs.get(0);
            String text = p.path("search").path(l).path("title").asString(Home.title(p, l, "full"));
            items.append("<li><a href=\"").append(Home.url(id.asString(), null, langs, l)).append("\" hreflang=\"").append(l)
                .append("\" lang=\"").append(l).append("\">").append(escape(text)).append("</a></li>");
        }
        return items.isEmpty() ? "" : "        <nav class=\"related\" aria-labelledby=\"related\"><h2 id=\"related\""
            + both(lang, "text", "related") + ">" + UI.getOrDefault(lang, UI.get("en")).get("related") + "</h2><ul>" + items
            + "</ul></nav>\n";
    }

    // ------------------------------------------------------------------------------------------------ tips ---

    static final String TIPS_PAGE = "tips";
    static final Map<String, Map<String, String>> TIP_UI = Map.of(
        "en", Map.of("link", "Liked it? Tip the author →", "amount", "Amount", "other", "More…",
            "otherLabel", "Your amount in US dollars", "wish", "Your wish", "button", "Tip with PayPal",
            "opens", "PayPal opens in a new tab.", "who", "Who is the author?"),
        "ru", Map.of("link", "Понравилось? Забашлять автору →", "amount", "Сумма", "other", "От души…",
            "otherLabel", "Своя сумма в долларах США", "wish", "Пожелание", "button", "Забашлять через PayPal",
            "opens", "PayPal откроется в новой вкладке.", "who", "Кто автор?"));

    static String tipLang(String lang) {
        return TIP_UI.containsKey(lang) ? lang : "en";
    }

    /**
     * The quiet line just above the footer (the same on the home and visits pages): a link to the tips page that names the article (?from=name), so the
     * form there suggests the article's own wish and reports the article to PayPal. "tip": false in the profile
     * docs/&lt;name&gt;.json leaves it out. The link to the resume stands beside it ({@link #resumeLink}).
     */
    static String tipLink(String name, String lang) {
        if (name.equals(TIPS_PAGE) || name.equals(RESUME_PAGE)) {
            return "";
        }
        Path profilePath = DOCS.resolve(name + ".json");
        JsonNode tip = Files.isRegularFile(profilePath) ? readJson(profilePath).path("tip") : JSON.missingNode();
        if (tip.isBoolean() && !tip.asBoolean()) {
            return "";
        }
        String l = tipLang(lang);
        String en = TIPS_PAGE + ".en.html?from=" + name, ru = TIPS_PAGE + ".ru.html?from=" + name;
        return "<p class=\"tip-line\" id=\"tip\"><a href=\"" + pick(l, en, ru) + "\" data-en=\"" + en + "\" data-ru=\"" + ru + "\""
            + pair("text", l, TIP_UI.get("en").get("link"), TIP_UI.get("ru").get("link")) + ">" + TIP_UI.get(l).get("link")
            + "</a>" + resumeLink(l) + "</p>\n";
    }

    // ---------------------------------------------------------------------------------------------- resume ---

    static final String RESUME_PAGE = "resume";

    /** docs/resume/resume.json: {"live": true} lets krm-demo.org have the resume; anything else keeps it on the preview. */
    static boolean resumeLive() {
        return readJson(DOCS.resolve("resume/resume.json")).path("live").asBoolean(false);
    }

    /** Bootstrap Icons "person-vcard" (MIT). */
    static final String VCARD = "<svg aria-hidden=\"true\" viewBox=\"0 0 16 16\" fill=\"currentColor\"><path d=\"M5 8a2 2 0 1 0 0-4 2 2 0 0 0 0 4"
        + "m4-2.5a.5.5 0 0 1 .5-.5h4a.5.5 0 0 1 0 1h-4a.5.5 0 0 1-.5-.5M9 8a.5.5 0 0 1 .5-.5h4a.5.5 0 0 1 0 1h-4A.5.5 0 0 1 9 8"
        + "m1 2.5a.5.5 0 0 1 .5-.5h3a.5.5 0 0 1 0 1h-3a.5.5 0 0 1-.5-.5\"/><path d=\"M2 2a2 2 0 0 0-2 2v8a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V4a2 2 0 0 0-2-2z"
        + "M1 4a1 1 0 0 1 1-1h12a1 1 0 0 1 1 1v8a1 1 0 0 1-1 1H8.96q.04-.245.04-.5C9 10.567 7.21 9 5 9c-2.086 0-3.8 1.398-3.984 3.181A1 1 0 0 1 1 12z\"/></svg>";

    /**
     * The link "About me" to the resume, docs/resume.&lt;lang&gt;.md. The rule of the site: wherever a link or a form asks for
     * a tip, this link stands beside it. Empty when the build has no resume (RESUME=off, scripts/build.sh).
     */
    public static String resumeLink(String lang) {
        if (!"on".equals(System.getenv("RESUME"))) {
            return "";
        }
        String en = RESUME_PAGE + ".en.html", ru = RESUME_PAGE + ".ru.html";
        return " <a class=\"resume-link\" href=\"" + pick(lang, en, ru) + "\" data-en=\"" + en + "\" data-ru=\"" + ru + "\">" + VCARD
            + "<span" + pair("text", lang, "About me", "О себе") + ">" + pick(lang, "About me", "О себе") + "</span></a>";
    }

    /**
     * Where the link at the top of the tips page may lead, by the value of ?from= (site/site.js, initTipBack()): JSON
     * {from: {"en": [address, text], "ru": [address, text]}}. Every page with a tip line is here and nothing else, so an
     * address never comes from the reader's URL. A new site that links to the tips page gets its line here.
     */
    static String tipBack() {
        ObjectNode pages = JSON.createObjectNode();
        backTo(pages, "visits", "visits.html", "Visits", "visits.html", "Посещения");
        backTo(pages, "reading", "reading.html", "Where readers linger", "reading.html", "Где залипают");
        backTo(pages, "books", "https://books.krm-demo.org/", "Books", "https://books.krm-demo.org/", "Книги");
        backTo(pages, "bookshelf", "https://bookshelf.krm-demo.org/", "Bookshelf", "https://bookshelf.krm-demo.org/", "Полка");
        try (Stream<Path> files = Files.list(DOCS)) {
            for (Path f : files.filter(x -> x.toString().endsWith(".json")).sorted().toList()) {
                String id = f.getFileName().toString().replaceFirst("\\.json$", "");
                JsonNode p = readJson(f);
                List<String> langs = new ArrayList<>();
                p.path("languages").forEach(l -> langs.add(l.asString()));
                if (tipLink(id, "en").isEmpty() || langs.isEmpty()
                    || !Files.isRegularFile(DOCS.resolve(Home.url(id, null, langs, langs.get(0)).replaceFirst("html$", "md")))) {
                    continue;   // no tip line, or not an article page of this site
                }
                String en = langs.contains("en") ? "en" : langs.get(0), ru = langs.contains("ru") ? "ru" : langs.get(0);
                backTo(pages, id, Home.url(id, null, langs, en) + "#tip", Home.title(p, "en", "medium"),
                    Home.url(id, null, langs, ru) + "#tip", Home.title(p, "ru", "medium"));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return pages.toString();
    }

    private static void backTo(ObjectNode pages, String from, String en, String enText, String ru, String ruText) {
        ObjectNode page = pages.putObject(from);
        page.putArray("en").add(en).add(enText);
        page.putArray("ru").add(ru).add(ruText);
    }

    /**
     * The tip form of the tips page: a plain form that opens PayPal in a new tab (no PayPal code on the page). The
     * amounts, the PayPal account and the general wish are in docs/tips/tips.json; an article's own wish is
     * "tip": {"wish": {"en": "…", "ru": "…"}} in its profile. The reader's text goes to PayPal as item_name (empty: the
     * suggested wish, site/site.js), the page the reader came from (?from=) as item_number.
     */
    static String tipForm(String lang) {
        JsonNode cfg = readJson(DOCS.resolve("tips/tips.json"));
        String l = tipLang(lang);
        Map<String, String> ui = TIP_UI.get(l);
        JsonNode paypal = cfg.path("paypal");
        StringBuilder amounts = new StringBuilder();
        for (JsonNode a : cfg.path("amounts")) {
            amounts.append("<label><input type=\"radio\" name=\"amount\" value=\"").append(a.asString()).append('"')
                .append(a.asInt() == cfg.path("amount").asInt() ? " checked" : "").append("><span>$").append(a.asString())
                .append("</span></label>");
        }
        // "More…": an empty amount, so PayPal asks for one; with JavaScript, the reader's own amount from the field
        // next to it (site/site.js)
        amounts.append("<label><input type=\"radio\" name=\"amount\" value=\"\"><span>").append(ui.get("other"))
            .append("</span></label><input class=\"tip-other\" type=\"number\" min=\"1\" max=\"10000\" step=\"1\"")
            .append(" inputmode=\"numeric\" placeholder=\"20\" aria-label=\"").append(ui.get("otherLabel")).append("\">");
        // the wishes of the articles, for site/site.js to pick by ?from=
        Map<String, String> wishes = new java.util.TreeMap<>();
        try (Stream<Path> files = Files.list(DOCS)) {
            for (Path f : files.filter(x -> x.toString().endsWith(".json")).sorted().toList()) {
                JsonNode w = readJson(f).path("tip").path("wish");
                if (w.has(l)) {
                    wishes.put(f.getFileName().toString().replaceFirst("\\.json$", ""), w.path(l).asString());
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        String general = cfg.path("wish").path(l).asString();
        String wishesJson = JSON.writeValueAsString(wishes);
        return "<div class=\"tip-wrap\"><form class=\"tip-form\" action=\"" + escape(paypal.path("action").asString()) + "\" method=\"get\" target=\"_blank\""
            + " data-wishes=\"" + escape(wishesJson) + "\">\n"
            + "    <input type=\"hidden\" name=\"business\" value=\"" + escape(paypal.path("business").asString()) + "\">\n"
            + "    <input type=\"hidden\" name=\"currency_code\" value=\"" + escape(paypal.path("currency").asString()) + "\">\n"
            + "    <input type=\"hidden\" name=\"no_recurring\" value=\"1\">\n"
            + "    <input type=\"hidden\" name=\"item_number\" value=\"" + TIPS_PAGE + "\">\n"
            + "    <fieldset class=\"tip-amounts\"><legend>" + ui.get("amount") + "</legend>" + amounts + "</fieldset>\n"
            + "    <label class=\"tip-wish\"><span>" + ui.get("wish") + "</span> <input type=\"text\" name=\"item_name\""
            + " maxlength=\"100\" placeholder=\"" + escape(general) + "\"></label>\n"
            + "    <button type=\"submit\">" + ui.get("button") + "</button>\n"
            + "    <p class=\"tip-opens\">" + ui.get("opens") + "</p>\n"
            + "</form></div>\n"
            + (resumeLink(l).isEmpty() ? "" : "<p class=\"tip-author\">" + ui.get("who") + resumeLink(l) + "</p>\n");
    }

    private static JsonNode readJson(Path file) {
        try {
            return JSON.readTree(read(file));
        } catch (JacksonException e) {
            throw new IllegalStateException("cannot read " + file, e);
        }
    }

    // ----------------------------------------------------------------------------------- math and code (Node) ---

    record Rendered(String html, int formulas, boolean mathInBrowser) {
    }

    /** The formulas and the code blocks of a page drawn by scripts/node-render.js, in one Node process. */
    static Rendered render(String html, Path src) {
        ObjectNode input = JSON.createObjectNode();
        ArrayNode math = input.putArray("math");
        ArrayNode code = input.putArray("code");
        Matcher mm = MATH.matcher(html);
        while (mm.find()) {
            boolean display = mm.group(1) != null || "display".equals(mm.group(2));
            math.addObject().put("tex", StringEscapeUtils.unescapeHtml4(display && mm.group(1) != null ? mm.group(1)
                : mm.group(3))).put("display", display);
        }
        Matcher cm = CODE.matcher(html);
        while (cm.find()) {
            code.addObject().put("lang", cm.group(1)).put("text", StringEscapeUtils.unescapeHtml4(cm.group(2)));
        }
        JsonNode out = node(input, src);
        boolean inBrowser = math.size() > 0 && !out.path("math").isArray();
        int[] i = {0, 0};
        String withMath = MATH.matcher(html).replaceAll(m -> {
            int k = i[0]++;
            String punct = m.group(4) == null ? "" : m.group(4);
            if (inBrowser) {
                String tex = m.group(1) != null ? m.group(1) : m.group(3);
                boolean display = m.group(1) != null || "display".equals(m.group(2));
                boolean alone = m.group(1) != null && html.lastIndexOf("<p>", m.start()) <= html.lastIndexOf("</p>", m.start());
                return Matcher.quoteReplacement(display ? (alone ? "<p>$$" + tex + "$$</p>" : "$$" + tex + "$$")
                    : "$" + tex + "$") + Matcher.quoteReplacement(punct);
            }
            String k2 = out.path("math").path(k).asString();
            // a display formula alone in its paragraph stands in a <p> of its own, as Python-Markdown had it
            boolean alone = m.group(1) != null && html.lastIndexOf("<p>", m.start()) <= html.lastIndexOf("</p>", m.start());
            if (alone || m.group(1) != null || "display".equals(m.group(2))) {
                return Matcher.quoteReplacement(alone ? "<p>" + k2 + "</p>" : k2);
            }
            boolean whole = m.group(3).contains("\\displaystyle") || glyphs(k2) <= WHOLE_FORMULA;
            return Matcher.quoteReplacement(!whole && punct.isEmpty() ? k2
                : "<span class=\"math-line\">" + (whole ? k2 : breakable(k2)) + punct + "</span>");
        });
        String withCode = CODE.matcher(withMath).replaceAll(m -> {
            int k = i[1]++;
            JsonNode h = out.path("code").path(k);
            String inner = h.isString() ? h.asString() : m.group(2);
            return Matcher.quoteReplacement("<div class=\"code\"><pre><code"
                + (m.group(1) != null ? " class=\"language-" + m.group(1) + "\"" : "") + ">" + inner + "</code></pre></div>");
        });
        return new Rendered(withCode, math.size(), inBrowser);
    }

    /** A drawn formula that may still break between its parts inside "white-space: nowrap" (.math-line in site.css). */
    private static String breakable(String katex) {
        String part = "<span class=\"base\">";
        return katex.replace("</span>" + part, "</span><wbr>" + part);
    }

    /** The number of visible characters of a drawn formula. */
    private static int glyphs(String katex) {
        String drawn = katex.substring(katex.indexOf("<span class=\"katex-html\""));
        return StringEscapeUtils.unescapeHtml4(drawn.replaceAll("<[^>]*>", "")).replaceAll("[\\s\\u200b]", "").length();
    }

    /** Runs scripts/node-render.js: {math: [html] or null (no KaTeX), code: [html or null]}; {} without Node. */
    static JsonNode node(JsonNode input, Path src) {
        if (input.path("math").isEmpty() && input.path("code").isEmpty()) {
            return JSON.createObjectNode();
        }
        try {
            Process p = new ProcessBuilder("node", "scripts/node-render.js").redirectError(ProcessBuilder.Redirect.PIPE)
                .start();
            try (var in = p.getOutputStream()) {
                in.write(JSON.writeValueAsBytes(input));
            }
            byte[] out = p.getInputStream().readAllBytes();
            String err = new String(p.getErrorStream().readAllBytes(), StandardCharsets.UTF_8);
            int exit = p.waitFor();
            if (exit != 0) {
                throw new IllegalStateException(src + ": KaTeX could not draw a formula:\n" + err);
            }
            return JSON.readTree(out);
        } catch (IOException | JacksonException e) {
            return JSON.createObjectNode();          // no Node: the browser draws the formulas, the code stays plain
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    // ---------------------------------------------------------------------------------------------- pieces ---

    /** Heading text to id: "1.4 Title" to "s1-4", "3. Title" to "s3", "References" / "Литература" to "references". */
    static String sectionId(String text) {
        Matcher m = Pattern.compile("\\s*(\\d+(?:\\.\\d+)*)[.\\s]").matcher(text);
        if (m.lookingAt()) {
            return "s" + m.group(1).replace('.', '-');
        }
        if (REFERENCE_HEADINGS.contains(text.strip().toLowerCase(Locale.ROOT))) {
            return "references";
        }
        String slug = Pattern.compile("[^\\w\\s-]", Pattern.UNICODE_CHARACTER_CLASS).matcher(text).replaceAll("")
            .strip().toLowerCase(Locale.ROOT);
        return Pattern.compile("[-\\s]+", Pattern.UNICODE_CHARACTER_CLASS).matcher(slug).replaceAll("-");
    }

    static String unique(String id, TreeSet<String> used) {
        String u = id;
        for (int n = 1; !used.add(u); n++) {
            u = id + "_" + n;
        }
        return u;
    }

    /** The contents: h2 entries, each with its h3 entries, as nested lists. */
    static String tocList(List<String[]> toc) {
        if (toc.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("<ol>");
        boolean open = false;
        int top = toc.stream().mapToInt(e -> Integer.parseInt(e[0])).min().orElse(2);
        for (int i = 0; i < toc.size(); i++) {
            String[] e = toc.get(i);
            boolean sub = Integer.parseInt(e[0]) > top;
            if (sub && !open) {
                sb.setLength(sb.length() - "</li>".length());
                sb.append("<ol>");
                open = true;
            } else if (!sub && open) {
                sb.append("</ol></li>");
                open = false;
            }
            sb.append("<li><a href=\"#").append(e[1]).append("\">").append(e[2]).append("</a></li>");
        }
        if (open) {
            sb.append("</ol></li>");
        }
        return sb.append("</ol>").toString();
    }

    /** A figure bigger than this stays a file of its own, loaded when the reader comes to it; build.sh copies the same ones. */
    static final int BIG_FIGURE = 300 * 1024;

    /**
     * An animation with more frames, x-smooth.svg beside a big x.svg, goes only to windows this wide: on a large screen
     * the turns of x.svg are visibly stepped, and a phone doesn't have to load the heavier file.
     */
    static final String SMOOTH_SCREEN = "(min-width: 1200px)";

    /**
     * The dark blue of names, dots and clocks in the figures drawn by core-utils. Pulp has a color of its own for them:
     * the variable --fig-label in a figure put into the page, a copy x-pulp.svg of a big one (made by build.sh).
     */
    static final String LABELS = "#12304a";

    /** The plane of the zero meridian of a globe: too dark for the dark skin, which gets a copy x-dark.svg (build.sh). */
    static final String MERIDIAN = "#8e24aa";

    /** A figure alone in a paragraph, &lt;img src="figures/x.svg"&gt;, becomes a &lt;figure&gt; with the SVG in it. */
    static String inlineFigures(String body) {
        return Pattern.compile("<p>(<img [^>]*src=\"figures/[^\"]+\\.svg\"[^>]*/?>)</p>").matcher(body).replaceAll(m -> {
            String tag = m.group(1);
            Matcher src = Pattern.compile("src=\"([^\"]+)\"").matcher(tag);
            src.find();
            Matcher alt = Pattern.compile("alt=\"([^\"]*)\"").matcher(tag);
            String svg = read(DOCS.resolve(src.group(1))).replaceAll("<\\?xml.*?\\?>", "").strip();
            if (svg.length() > BIG_FIGURE) {
                Matcher box = Pattern.compile("^<svg[^>]*?\\swidth=\"(\\d+)\" height=\"(\\d+)\"").matcher(svg);
                String size = box.find() ? " width=\"" + box.group(1) + "\" height=\"" + box.group(2) + "\"" : "";
                String rest = "\" alt=\"" + (alt.find() ? alt.group(1) : "") + "\"" + size + " loading=\"lazy\"";
                String img = "<img src=\"" + src.group(1) + rest;
                boolean smooth = Files.exists(DOCS.resolve(src.group(1).replace(".svg", "-smooth.svg")));
                if (!svg.contains(LABELS)) {
                    return Matcher.quoteReplacement("<figure>" + smooth(img + ">", smooth) + "</figure>");
                }
                // a hidden lazy picture is not loaded: a reader gets only the one of the skin
                boolean dark = svg.contains(MERIDIAN);
                return Matcher.quoteReplacement("<figure>"
                    + smooth(img + " class=\"not-pulp" + (dark ? " not-dark" : "") + "\">", smooth)
                    + smooth(img.replace(".svg\"", "-pulp.svg\"") + " class=\"only-pulp\">", smooth)
                    + (dark ? smooth(img.replace(".svg\"", "-dark.svg\"") + " class=\"only-dark\">", smooth) : "") + "</figure>");
            }
            svg = svg.replace(LABELS, "var(--fig-label," + LABELS + ")");
            svg = svg.replaceFirst("\\s(width|height)=\"\\d+\"", "").replaceFirst("\\s(width|height)=\"\\d+\"", "");
            String label = alt.find() && !alt.group(1).isEmpty() ? " aria-label=\"" + alt.group(1) + "\"" : "";
            return Matcher.quoteReplacement("<figure role=\"img\"" + label + ">\n" + svg + "\n</figure>");
        });
    }

    /** The picture of a big figure, with the smoother file for wide windows when there is one: x-dark.svg has x-smooth-dark.svg. */
    static String smooth(String img, boolean smooth) {
        if (!smooth) {
            return img;
        }
        Matcher src = Pattern.compile("src=\"([^\"]+?)(-pulp|-dark)?\\.svg\"").matcher(img);
        src.find();
        String skin = src.group(2) == null ? "" : src.group(2);
        return "<picture><source media=\"" + SMOOTH_SCREEN + "\" srcset=\"" + src.group(1) + "-smooth" + skin + ".svg\">" + img + "</picture>";
    }

    /** External links open in a new tab; links within this site (relative, or to krm-demo.org) stay in the same one. */
    static String external(String tag) {
        Matcher h = Pattern.compile("href=\"([^\"]+)\"").matcher(tag);
        if (!h.find() || tag.contains("target=") || !h.group(1).matches("https?://.*")
            || h.group(1).matches("https?://(www\\.)?krm-demo\\.org(/.*|$)") || h.group(1).startsWith(PRIVATE_SITE)) {
            return tag;
        }
        return tag.substring(0, tag.length() - 1) + " target=\"_blank\" rel=\"noopener\">";
    }

    // ----------------------------------------------------------------------------------------- private links ---
    // The private site private.krm-demo.org shows a page only to readers who sign in with GitHub and are invited to
    // its repository. A link to it opens in the same tab (the private site sends a guest to sign in and back).

    static final String PRIVATE_SITE = "https://private.krm-demo.org/";

    /** Bootstrap Icons "lock-fill" (MIT). */
    static final String LOCK = "<svg class=\"lock\" aria-hidden=\"true\" viewBox=\"0 0 16 16\" fill=\"currentColor\"><path d=\"M8 1a2 2 0 0 1 2 2v4H6V3a2 2 0 0 1 2-2m3 6V3a3 3 0 0 0-6 0v4a2 2 0 0 0-2 2v5a2 2 0 0 0 2 2h6a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2\"/></svg>";

    /**
     * Every link to the private site, written in Markdown as an ordinary link: the class "private-link", a lock in front
     * and a tooltip saying who can read it. The tooltip follows the sign-in hint (site/site.js).
     */
    static String privateLinks(String body, String lang) {
        String guestEn = "For invited readers: sign in with GitHub", guestRu = "Для приглашённых читателей: вход через GitHub";
        return Pattern.compile("<a href=\"(" + Pattern.quote(PRIVATE_SITE) + "[^\"]*)\"([^>]*)>").matcher(body).replaceAll(m ->
            Matcher.quoteReplacement("<a class=\"private-link\" href=\"" + m.group(1) + "\"" + m.group(2)
                + pair("title", lang, guestEn, guestRu) + ">" + LOCK));
    }

    /**
     * The end of a private article: "private": {"url": "https://private.krm-demo.org/<repo>/…"} in its profile (the url
     * may also be {"en": …, "ru": …}). The page itself is only a teaser; this block links to the full text. Its words
     * follow the sign-in hint: "Sign in with GitHub to read" or "Open". An article may give its own invitation
     * ("note" and "guest": {"en": …, "ru": …}) and the place its guests come from ("origin": {"href": …, "en": …, "ru": …}),
     * shown with the GitHub mark.
     */
    static String privateMore(String name, String lang) {
        Path profilePath = DOCS.resolve(name + ".json");
        JsonNode priv = Files.isRegularFile(profilePath) ? readJson(profilePath).path("private") : JSON.missingNode();
        if (priv.isMissingNode()) {
            return "";
        }
        JsonNode u = priv.path("url");
        String url = u.isObject() ? u.path(lang).asString(u.path("en").asString()) : u.asString();
        if (!url.startsWith(PRIVATE_SITE)) {
            throw new IllegalStateException(profilePath + ": private.url must start with " + PRIVATE_SITE);
        }
        JsonNode note = priv.path("note");
        String noteEn = note.path("en").asString("The rest of the story is for invited readers.");
        String noteRu = note.path("ru").asString("Продолжение — для приглашённых читателей.");
        JsonNode guest = priv.path("guest");
        String guestEn = guest.path("en").asString("Sign in with GitHub to read →");
        String guestRu = guest.path("ru").asString("Войти через GitHub, чтобы прочитать →");
        String userEn = "Open →", userRu = "Открыть →";
        String more = "\n<p class=\"private-more\"><span" + pair("text", lang, noteEn, noteRu) + ">" + pick(lang, noteEn, noteRu)
            + "</span> <a href=\"" + escape(url) + "\"><span class=\"private-guest\"" + pair("text", lang, guestEn, guestRu) + ">"
            + pick(lang, guestEn, guestRu) + "</span><span class=\"private-user\"" + pair("text", lang, userEn, userRu) + ">"
            + pick(lang, userEn, userRu) + "</span></a></p>\n";
        JsonNode origin = priv.path("origin");
        if (origin.isObject()) {
            String href = origin.path("href").asString();
            if (!href.startsWith("https://github.com/") && !href.startsWith(PRIVATE_SITE)) {
                throw new IllegalStateException(profilePath + ": private.origin.href must start with https://github.com/ or "
                    + PRIVATE_SITE);
            }
            String en = origin.path("en").asString(), ru = origin.path("ru").asString(en);
            more += "<p class=\"private-origin\"><a href=\"" + escape(href) + "\">" + GITHUB_MARK + "<span"
                + pair("text", lang, en, ru) + ">" + pick(lang, en, ru) + "</span></a></p>\n";
        }
        return more;
    }

    /** The GitHub mark (Octicons "mark-github", MIT), coloured by the text around it. */
    static final String GITHUB_MARK = "<svg class=\"github-mark\" viewBox=\"0 0 16 16\" width=\"28\" height=\"28\" aria-hidden=\"true\">"
        + "<path fill=\"currentColor\" d=\"M8 0c4.42 0 8 3.58 8 8a8.013 8.013 0 0 1-5.45 7.59c-.4.08-.55-.17-.55-.38 0-.27.01-1.13.01-2.2 "
        + "0-.75-.25-1.23-.54-1.48 1.78-.2 3.65-.88 3.65-3.95 0-.88-.31-1.59-.82-2.15.08-.2.36-1.02-.08-2.12 0 0-.67-.22-2.2.82-.64-.18-1.32-.27-2-.27"
        + "-.68 0-1.36.09-2 .27-1.53-1.03-2.2-.82-2.2-.82-.44 1.1-.16 1.92-.08 2.12-.51.56-.82 1.28-.82 2.15 0 3.06 1.86 3.75 3.64 3.95-.23.2-.44.55"
        + "-.51 1.07-.46.21-1.61.55-2.33-.66-.15-.24-.6-.83-1.23-.82-.67.01-.27.38.01.53.34.19.73.9.82 1.13.16.45.68 1.31 2.69.94 0 .67.01 1.3.01 "
        + "1.49 0 .21-.15.45-.55.38A7.995 7.995 0 0 1 0 8c0-4.42 3.58-8 8-8Z\"/></svg>";

    // ---------------------------------------------------------------------------------------------- dates ---

    /**
     * The quiet line under the navigation: when the article reached krm-demo.org (the exact times and the preview in
     * the tooltip), the release, the Markdown source and the visit badge. The dates come from git: the first commit of
     * the article's files and the first v* tag that contains it.
     */
    static String dates(String name, String lang, String sourceHref) {
        PathHistory git = PathHistory.of(new File("."), "v", "docs/" + name + "{.json,.md,.*.md}");
        List<String> items = new ArrayList<>();
        if (git.isKnown()) {
            String previewEn = "Preview: " + dayTime(git.first(), "en"), previewRu = "Превью: " + dayTime(git.first(), "ru");
            if (git.tag() != null) {
                String tipEn = "krm-demo.org: " + dayTime(git.tagged(), "en") + " · " + previewEn;
                String tipRu = "krm-demo.org: " + dayTime(git.tagged(), "ru") + " · " + previewRu;
                items.add(item("<time datetime=\"" + iso(git.tagged()) + "\"" + pair("title", lang, tipEn, tipRu)
                    + pair("text", lang, Home.day(git.tagged(), "en"), Home.day(git.tagged(), "ru")) + ">"
                    + pick(lang, Home.day(git.tagged(), "en"), Home.day(git.tagged(), "ru")) + "</time>", ""));
                items.add(item(git.tag(), "meta-tag"));
            } else {
                String en = "preview " + Home.day(git.first(), "en"), ru = "превью " + Home.day(git.first(), "ru");
                items.add(item("<time datetime=\"" + iso(git.first()) + "\"" + pair("title", lang, previewEn, previewRu)
                    + pair("text", lang, en, ru) + ">" + pick(lang, en, ru) + "</time>", ""));
                items.add(item("<span" + pair("text", lang, "not on krm-demo.org yet", "на krm-demo.org ещё нет") + ">"
                    + pick(lang, "not on krm-demo.org yet", "на krm-demo.org ещё нет") + "</span>", ""));
            }
        }
        items.add(item("<a href=\"" + sourceHref + "\" target=\"_blank\" rel=\"noopener\">Markdown</a>", ""));
        items.addAll(notebook(name, lang));
        items.add("<span id=\"visit-badge\" class=\"meta-item\"></span>");
        return "        <p class=\"article-meta\">" + String.join("", items) + "</p>\n";
    }

    static final String NOTEBOOKS = "notebooks";
    static final String COLAB = "https://colab.research.google.com/github/krm-demo/krm-demo-org-site/blob/main/";

    /**
     * The article as a Jupyter notebook, when notebooks/&lt;name&gt;.&lt;lang&gt;.ipynb exists (notebooks/README.md):
     * "Jupyter" opens it on GitHub with its saved outputs, "Colab" runs it. No field in the profile: the file decides.
     */
    static List<String> notebook(String name, String lang) {
        String file = NOTEBOOKS + "/" + name + "." + lang + ".ipynb";
        if (!Files.isRegularFile(Path.of(file))) {
            return List.of();
        }
        return List.of(
            item("<a href=\"" + REPO_URL + "/blob/main/" + file + "\" target=\"_blank\" rel=\"noopener\""
                + pair("title", lang, "This article as a Jupyter notebook: the pictures drawn by th-tool, on GitHub",
                    "Эта статья как ноутбук Jupyter: рисунки нарисовал th-tool, на GitHub") + ">Jupyter</a>", ""),
            item("<a href=\"" + COLAB + file + "\" target=\"_blank\" rel=\"noopener\""
                + pair("title", lang, "Run this article in Google Colab: change a number, run the cell again",
                    "Запустить статью в Google Colab: поменяйте число и запустите ячейку снова") + ">Colab</a>", ""));
    }

    // ------------------------------------------------------------------------- the site's texts, both languages ---
    // An article is written in one language; the site's texts around it (header, date line, contents, notes) follow
    // the reader's language. Each carries both, data-en-* and data-ru-*, and site/site.js shows the reader's
    // (the same mechanism as the home page); without JavaScript the article's language is shown.

    static String pick(String lang, String en, String ru) {
        return lang.equals("ru") ? ru : en;
    }

    /** data-en-&lt;what&gt;="…" data-ru-&lt;what&gt;="…", and for a title or label the attribute itself in the page's language. */
    static String pair(String what, String lang, String en, String ru) {
        String own = switch (what) {
            case "title" -> " title=\"" + escape(pick(lang, en, ru)) + "\"";
            case "label" -> " aria-label=\"" + escape(pick(lang, en, ru)) + "\"";
            default -> "";
        };
        return own + " data-en-" + what + "=\"" + escape(en) + "\" data-ru-" + what + "=\"" + escape(ru) + "\"";
    }

    /** pair() for a text of UI. */
    static String both(String lang, String what, String key) {
        return pair(what, lang, UI.get("en").get(key), UI.get("ru").get(key));
    }

    /** The note above an article that exists in one language, shown when the reader's language is another one. */
    static String onlyIn(String lang) {
        String en = lang.equals("ru") ? "This article is only in Russian." : "This article is only in English.";
        String ru = lang.equals("ru") ? "Эта статья есть только на русском." : "Эта статья есть только на английском.";
        return "        <p class=\"lang-note\" hidden" + pair("text", lang, en, ru) + ">" + pick(lang, en, ru) + "</p>\n";
    }

    private static String item(String inner, String cls) {
        return "<span class=\"meta-item" + (cls.isEmpty() ? "" : " " + cls) + "\">" + inner + "</span>";
    }

    /** 2026-Nov-19 23:05 EST / 19 ноя 2026, 23:05 EST, in the site's time zone. */
    static String dayTime(OffsetDateTime moment, String lang) {
        ZonedDateTime d = moment.atZoneSameInstant(Home.ZONE);
        String zone = DateTimeFormatter.ofPattern("zzz", Locale.US).format(d);
        return Home.day(moment, lang) + (lang.equals("ru") ? ", " : " ")
            + String.format("%02d:%02d", d.getHour(), d.getMinute()) + " " + zone;
    }

    /** As Python's html.escape: only &amp; &lt; &gt; " and ', the rest of the text as it is. */
    static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
            .replace("'", "&#x27;");
    }

    static String iso(OffsetDateTime t) {
        return DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ssxxx").format(t);
    }

    private static String read(Path file) {
        try {
            return Files.readString(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("cannot read " + file, e);
        }
    }
}
