import org.krmdemo.thtool.helpers.PathHistory;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * The home page's lists, for the template site/index.html (th-tool, as {@code cu.home}).
 *
 * <p>Reads docs/categories.json and every docs/&lt;id&gt;.json profile (README, "Article profiles"), takes the dates
 * from git (first and last change of the article's files, the first v* tag that contains it) and returns plain maps
 * ready to print: titles, links, dates already formatted in English and Russian. A Russian value is null when it is
 * the same as the English one, so the template writes no data-ru-* attribute for it.
 *
 * <p>A bad profile (id not the file name, unknown category, no English title, icon file missing) stops the build, and so
 * does a profile without a rank or with the rank of another one.
 */
public final class Home {

    /** How many entries the top of the home page shows. */
    static final int EXHIBITION_SHOWN = 4;
    static final ZoneId ZONE = ZoneId.of("America/New_York");
    static final String[] MONTHS_EN = {"Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"};
    static final String[] MONTHS_RU = {"янв", "фев", "мар", "апр", "мая", "июн", "июл", "авг", "сен", "окт", "ноя", "дек"};

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final Path DOCS = Path.of("docs");
    static final String SITE_URL = "https://krm-demo.org/";

    /** The interactive pages that people look for by themselves, both languages in one file: listed in sitemap.xml. */
    static final List<String> INTERACTIVE = List.of("projects/hanging-chain/demo.html", "projects/torricelli/demo.html", "projects/torricelli/steiner3d.html");

    /** A link in a summary, as in Markdown: [words](address); the address is relative to the home page. */
    private static final Pattern SUMMARY_LINK = Pattern.compile("\\[([^\\]]+)\\]\\(([^()\\s\"]+)\\)");

    /** A formula in a summary. */
    private static final Pattern SUMMARY_MATH = Pattern.compile("\\$([^$]+)\\$");

    private static String mathHead = "";
    private static List<Map<String, Object>> categories;
    private static List<Map<String, Object>> items;

    private Home() {
    }

    /** The category chips, in the order of docs/categories.json, with the number of entries in each. */
    public static synchronized List<Map<String, Object>> categories() {
        load();
        return categories;
    }

    /** The Collection: every entry, newest change first. */
    public static synchronized List<Map<String, Object>> items() {
        load();
        return items;
    }

    /**
     * The top of the home page: every entry by its "rank", the smallest number first. Each one has also "first" (true: it is
     * among the {@value #EXHIBITION_SHOWN} that a new reader sees, with every category on) and "beside" (the article that
     * already links to it: home.js leaves it out while the category of that article is on).
     * home.js picks from these rows by the chips and by the reader's choice, Recommended or Recently updated.
     */
    public static List<Map<String, Object>> exhibition() {
        List<Map<String, Object>> ranked = new ArrayList<>();
        int count = 0;
        for (Map<String, Object> p : items().stream().sorted(Comparator.comparing(p -> (Integer) p.get("rank"))).toList()) {
            Map<String, Object> row = new LinkedHashMap<>(p);
            row.put("first", p.get("beside") == null && count++ < EXHIBITION_SHOWN);
            ranked.add(row);
        }
        return ranked;
    }

    /** How many entries the top of the home page shows. */
    public static int shown() {
        return EXHIBITION_SHOWN;
    }

    /**
     * Every profile needs a "rank" of its own, a whole number from 1 up; otherwise the build stops and says which numbers
     * are free, next to the clash or after the last one. "beside" must name another profile.
     */
    private static void checkRanks(List<Map<String, Object>> list) {
        Map<Integer, String> taken = new TreeMap<>();
        list.stream().filter(p -> p.get("rank") != null).forEach(p -> taken.putIfAbsent((Integer) p.get("rank"), (String) p.get("id")));
        for (Map<String, Object> p : list) {
            String file = p.get("id") + ".json: ";
            Integer rank = (Integer) p.get("rank");
            if (rank == null) {
                throw new IllegalStateException(file + "\"rank\" is required, a whole number from 1 up, smaller is higher;"
                    + " any number that is not taken is free: " + taken);
            }
            if (!taken.get(rank).equals(p.get("id"))) {
                int down = rank;
                int up = rank;
                while (taken.containsKey(down)) {
                    down--;
                }
                while (taken.containsKey(up)) {
                    up++;
                }
                throw new IllegalStateException(file + "rank " + rank + " is taken by " + taken.get(rank)
                    + "; the nearest free numbers: " + (down > 0 ? down + ", " : "") + up);
            }
            Object beside = p.get("beside");
            if (beside != null && (beside.equals(p.get("id")) || !taken.containsValue(beside))) {
                throw new IllegalStateException(file + "\"beside\" must be the id of another profile, not " + beside);
            }
        }
    }

    /**
     * Every page of the site by its path, for the visits page: {"/fft.en.html": {"id", "lang", "en", "ru", "category"}},
     * with "/" for the home page. As JSON that can stand inside a script element.
     */
    public static String pagesJson() {
        Map<String, Object> pages = new LinkedHashMap<>();
        pages.put("/", Map.of("id", "", "lang", "", "en", "Home page", "ru", "Главная страница", "category", ""));
        for (Map<String, Object> p : items()) {
            if (Boolean.TRUE.equals(p.get("external"))) {
                continue;
            }
            @SuppressWarnings("unchecked")
            List<Map<String, String>> langs = (List<Map<String, String>>) p.get("langs");
            for (Map<String, String> l : langs) {
                Map<String, Object> page = new LinkedHashMap<>();
                page.put("id", p.get("id"));
                page.put("lang", l.get("code"));
                page.put("en", p.get("titleMediumEn"));
                page.put("ru", p.get("titleMediumRu") != null ? p.get("titleMediumRu") : p.get("titleMediumEn"));
                page.put("category", p.get("category"));
                pages.put("/" + l.get("url"), page);
            }
        }
        return JSON.writeValueAsString(pages).replace("</", "<\\/");
    }

    /**
     * The entries of sitemap.xml (the template site/sitemap.xml): the home page, then every page built from
     * docs/*.md, by name and language, then {@link #INTERACTIVE}. Each: "loc", "lastmod" (the UTC day of the last change of the page's Markdown
     * in git, or updatedAt of the profile without git; the home page: the latest of them; null without one) and "alternates" ([{"hreflang", "href"}], the translations and
     * x-default, empty for a page in one language).
     */
    public static List<Map<String, Object>> sitemap() {
        Map<String, Map<String, String>> pages = new java.util.TreeMap<>();   // name -> {lang or "": url}
        try (Stream<Path> files = Files.list(DOCS)) {
            for (Path md : files.filter(f -> f.toString().endsWith(".md")).sorted().toList()) {
                String base = md.getFileName().toString().replaceFirst("\\.md$", "");
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("(.*)\\.([a-z]{2})").matcher(base);
                String name = m.matches() ? m.group(1) : base;
                String lang = m.matches() ? m.group(2) : "";
                if (name.equals(Article.RESUME_PAGE) && !Article.resumeLive()) {
                    continue;   // only on the preview for now
                }
                pages.computeIfAbsent(name, n -> new java.util.TreeMap<>()).put(lang, SITE_URL + base + ".html");
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<String, String> updated = new LinkedHashMap<>();
        for (String name : pages.keySet()) {
            Path profile = DOCS.resolve(name + ".json");
            PathHistory git = PathHistory.of(new File("."), "v", "docs/" + name + "{.md,.*.md}");   // not the profile: a new rank changes no page
            if (git.isKnown()) {
                updated.put(name, git.last().atZoneSameInstant(ZoneId.of("UTC")).toLocalDate().toString());
            } else if (Files.isRegularFile(profile)) {
                String stamp = read(profile).path("updatedAt").asString("");
                if (!stamp.isEmpty()) {
                    updated.put(name, OffsetDateTime.parse(stamp).atZoneSameInstant(ZoneId.of("UTC")).toLocalDate().toString());
                }
            }
        }
        List<Map<String, Object>> entries = new ArrayList<>();
        entries.add(entry(SITE_URL, updated.values().stream().max(Comparator.naturalOrder()).orElse(null), List.of()));
        pages.forEach((name, versions) -> {
            List<Map<String, String>> alternates = new ArrayList<>();
            if (versions.size() > 1) {
                versions.forEach((code, url) -> alternates.add(Map.of("hreflang", code, "href", url)));
                alternates.add(Map.of("hreflang", "x-default", "href",
                    versions.getOrDefault("en", versions.values().iterator().next())));
            }
            versions.values().forEach(url -> entries.add(entry(url, updated.get(name), alternates)));
        });
        for (String page : INTERACTIVE) {
            PathHistory git = PathHistory.of(new File("."), "v", "site/" + page);
            entries.add(entry(SITE_URL + page, git.isKnown()
                ? git.last().atZoneSameInstant(ZoneId.of("UTC")).toLocalDate().toString() : null, List.of()));
        }
        return entries;
    }

    private static Map<String, Object> entry(String loc, String lastmod, List<Map<String, String>> alternates) {
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("loc", loc);
        e.put("lastmod", lastmod);
        e.put("alternates", alternates);
        return e;
    }

    private static void load() {
        if (items != null) {
            return;
        }
        JsonNode cats = read(DOCS.resolve("categories.json")).path("categories");
        Map<String, JsonNode> catById = new LinkedHashMap<>();
        cats.forEach(c -> catById.put(c.path("id").asString(), c.path("title")));

        List<Map<String, Object>> list = new ArrayList<>();
        try (Stream<Path> files = Files.list(DOCS)) {
            for (Path file : files.filter(f -> f.toString().endsWith(".json")).sorted().toList()) {
                if (!file.getFileName().toString().equals("categories.json")) {
                    list.add(item(file, catById));
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        checkRanks(list);
        list.sort(Comparator.comparing((Map<String, Object> p) -> (OffsetDateTime) p.get("changed")).reversed());

        List<Map<String, Object>> chips = new ArrayList<>();
        catById.forEach((id, title) -> {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("id", id);
            c.put("en", title.path("en").asString());
            c.put("ru", ru(title.path("ru").asString(null), title.path("en").asString()));
            c.put("count", list.stream().filter(p -> id.equals(p.get("category"))).count());
            chips.add(c);
        });
        categories = chips;
        items = list;
    }

    private static Map<String, Object> item(Path file, Map<String, JsonNode> catById) {
        JsonNode p = read(file);
        String name = file.getFileName().toString();
        String id = p.path("id").asString();
        if (!name.equals(id + ".json")) {
            throw new IllegalStateException(name + ": id must be the file name without .json");
        }
        String category = p.path("category").asString();
        JsonNode catTitle = catById.get(category);
        if (catTitle == null) {
            throw new IllegalStateException(name + ": unknown category '" + category + "' (see docs/categories.json)");
        }
        if (!p.path("title").path("en").has("full")) {
            throw new IllegalStateException(name + ": title.en.full is required");
        }
        String link = p.path("link").asString(null);
        List<String> languages = new ArrayList<>();
        p.path("languages").forEach(l -> languages.add(l.asString()));

        PathHistory git = PathHistory.of(new File("."), "v", "docs/" + id + "{.json,.md,.*.md}");
        // "updated": the last change of the text (docs/<id>.md, docs/<id>.<lang>.md); for a project without Markdown, the
        // profile's own updatedAt. So editing a profile detail (the rank, a tip wish, a summary) makes nothing look new
        boolean hasText;
        try (Stream<Path> files = Files.list(DOCS)) {
            hasText = files.map(f -> f.getFileName().toString()).anyMatch(f -> f.matches(java.util.regex.Pattern.quote(id)
                + "(\\.[a-z]{2})?\\.md"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        PathHistory text = hasText ? PathHistory.of(new File("."), "v", "docs/" + id + "{.md,.*.md}") : null;
        OffsetDateTime changed = text != null && text.isKnown() ? text.last() : OffsetDateTime.parse(p.path("updatedAt").asString());

        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("category", category);
        m.put("rank", p.path("rank").isInt() && p.path("rank").asInt() > 0 ? (Integer) p.path("rank").asInt() : null);
        m.put("beside", p.path("beside").asString(null));
        m.put("categoryEn", catTitle.path("en").asString());
        m.put("categoryRu", ru(catTitle.path("ru").asString(null), catTitle.path("en").asString()));
        // a private article (its full text on private.krm-demo.org, see Article.privateMore): a lock after the title
        m.put("lock", p.has("private") ? "<span class=\"private-mark\" title=\"For invited readers\" data-en-title=\"For invited readers\""
            + " data-ru-title=\"Для приглашённых читателей\">" + Article.LOCK + "</span>" : "");
        m.put("external", link != null);
        m.put("linkLabel", p.path("linkLabel").asString("GitHub"));
        m.put("urlEn", url(id, link, languages, "en"));
        m.put("urlRu", link == null && languages.size() > 1 && languages.contains("ru") ? url(id, null, languages, "ru") : null);
        m.put("page", link == null ? url(id, null, languages, "en") : "");
        for (String size : List.of("full", "medium")) {
            String en = title(p, "en", size);
            String suffix = Character.toUpperCase(size.charAt(0)) + size.substring(1);
            m.put("title" + suffix + "En", en);
            m.put("title" + suffix + "Ru", p.path("title").has("ru") ? ru(title(p, "ru", size), en) : null);
        }
        String summaryEn = p.path("summary").path("en").asString("");
        String summaryRu = ru(p.path("summary").path("ru").asString(null), summaryEn);
        m.put("summaryEn", summaryHtml(summaryEn, file));
        m.put("summaryRu", summaryRu == null ? null : summaryHtml(summaryRu, file));
        m.put("glyph", badged(p, icon(p, "large", "glyph", name), name));
        m.put("itemIcon", badged(p, icon(p, "small", "item-icon", name), name));
        m.put("changed", changed);
        m.put("changedIso", changed.toString());
        m.put("updatedEn", "updated " + day(changed, "en"));
        m.put("updatedRu", "обновлено " + day(changed, "ru"));
        if (git.tag() != null) {
            m.put("liveEn", "live " + day(git.tagged(), "en"));
            m.put("liveRu", "на сайте с " + day(git.tagged(), "ru"));
            m.put("liveTag", git.tag());
        } else if (git.isKnown()) {
            m.put("liveEn", "preview only");
            m.put("liveRu", "только превью");
        }
        List<Map<String, String>> langs = new ArrayList<>();
        if (link == null) {
            for (String lang : languages) {
                langs.add(Map.of(
                    "code", lang,
                    "label", lang.toUpperCase(),
                    "url", url(id, null, languages, lang),
                    "hint", lang.equals("en") ? "English" : "Русский: " + title(p, lang, "full")));
            }
        }
        m.put("langs", langs);
        StringBuilder search = new StringBuilder(category);
        p.path("title").forEach(t -> t.forEach(v -> search.append(' ').append(v.asString())));
        // what search engines show names the topic in plain words, however short or playful the summary is
        p.path("search").forEach(t -> t.forEach(v -> search.append(' ').append(v.asString())));
        // a formula is searched by its words: $\log N$ as "log n", a link by its words without the address
        p.path("summary").forEach(v -> search.append(' ').append(SUMMARY_MATH.matcher(SUMMARY_LINK.matcher(v.asString()).replaceAll("$1"))
            .replaceAll(f -> Matcher.quoteReplacement(f.group(1).replaceAll("[\\\\{}]+", " ").strip()))));
        m.put("search", search.toString().toLowerCase());
        return m;
    }

    /** A summary as HTML: the text escaped, the links written as in Markdown, the formulas ($...$, as in the articles) drawn with KaTeX. */
    static String summaryHtml(String text, Path file) {
        String html = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        html = SUMMARY_MATH.matcher(html)
            .replaceAll(f -> Matcher.quoteReplacement("<span class=\"math inline\">" + f.group(1) + "</span>"));
        html = SUMMARY_LINK.matcher(html).replaceAll("<a href=\"$2\">$1</a>");
        Article.Rendered r = Article.render(html, file);
        if (r.formulas() > 0) {
            mathHead = r.mathInBrowser() ? Article.MATH_HEAD_BROWSER : Article.MATH_HEAD_STATIC;
        }
        return r.html();
    }

    /** What the formulas of the summaries need in the head of the home page; empty when there are none. */
    public static synchronized String mathHead() {
        load();
        return mathHead;
    }

    /** Where the entry opens in a language: its own link, or id.lang.html, or id.html for a one-language article. */
    static String url(String id, String link, List<String> languages, String lang) {
        if (link != null) {
            return link;
        }
        return languages.size() > 1 ? id + "." + lang + ".html" : id + ".html";
    }

    static String title(JsonNode p, String lang, String size) {
        JsonNode t = p.path("title").has(lang) ? p.path("title").path(lang) : p.path("title").path("en");
        return t.has(size) ? t.path(size).asString() : t.path("full").asString();
    }

    /** The Russian text, or null when there is none or it is the same as the English one. */
    static String ru(String ru, String en) {
        return ru == null || ru.equals(en) ? null : ru;
    }

    /**
     * The icon with a small brand icon in its lower right corner when the profile has "badge": "bench" (an article about
     * a benchmark: the μ alone, site/brand/badge-bench.svg, drawn by brand/make-icons.sh). Without "badge" the icon is unchanged.
     */
    static String badged(JsonNode p, String icon, String name) {
        String badge = p.path("badge").asString(null);
        if (badge == null) {
            return icon;
        }
        if (!Files.isRegularFile(Path.of("site", "brand", "badge-" + badge + ".svg"))) {
            throw new IllegalStateException(name + ": badge '" + badge + "' has no site/brand/icon-" + badge + "-circle.svg");
        }
        return "<span class=\"badged\">" + icon + "<img class=\"corner-badge\" src=\"brand/badge-" + badge
            + ".svg\" alt=\"\" aria-hidden=\"true\"></span>";
    }

    /** The icon's SVG drawn into the page with a class, or an empty placeholder. */
    static String icon(JsonNode p, String size, String cssClass, String name) {
        String path = p.path("icon").path(size).asString(null);
        if (path == null) {
            return "<span class=\"" + cssClass + "\" aria-hidden=\"true\"></span>";
        }
        Path file = DOCS.resolve(path);
        if (!Files.isRegularFile(file)) {
            throw new IllegalStateException(name + ": icon." + size + " " + path + " not found in docs/");
        }
        try {
            String svg = Files.readString(file).strip().replaceFirst("\\s+xmlns=\"[^\"]*\"", "");
            return svg.replaceFirst("<svg", "<svg class=\"" + cssClass + "\" aria-hidden=\"true\"");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** 2026-Nov-19 / 19 ноя 2026, in the site's time zone. */
    static String day(OffsetDateTime moment, String lang) {
        ZonedDateTime d = moment.atZoneSameInstant(ZONE);
        return lang.equals("ru")
            ? d.getDayOfMonth() + " " + MONTHS_RU[d.getMonthValue() - 1] + " " + d.getYear()
            : String.format("%d-%s-%02d", d.getYear(), MONTHS_EN[d.getMonthValue() - 1], d.getDayOfMonth());
    }

    private static JsonNode read(Path file) {
        try {
            return JSON.readTree(file.toFile());
        } catch (JacksonException e) {
            throw new IllegalStateException("cannot read " + file, e);
        }
    }
}
