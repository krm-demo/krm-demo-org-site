# A turnkey site for a friend: from a mailbox to CloudFront

*A step-by-step recipe used to put up the site of a small building company in Mallorca, [facade-service-pro.com](https://facade-service-pro.com), in two evenings: four languages, three looks, publishing on every commit, its own visit counter, and all of it on AWS for pocket change. What the site is about does not matter here: this is the order of work, and it can be repeated for any friend with any business. Two of us did it: the owner pressing buttons in consoles, and Claude doing everything that can be done with commands. The mistakes and do-overs along the way are left out; what remains are the steps in the order worth doing them. As of December 2026.*

**The short version.** The business gets its own mailbox, its own organization on [GitHub](https://github.com/){: .tech}, its own separate [AWS](https://aws.amazon.com/){: .tech} account and its own domain. Pages are built from plain text files into a static site, kept in a private [Amazon S3](https://aws.amazon.com/s3/){: .tech} bucket and served over HTTPS by [Amazon CloudFront](https://aws.amazon.com/cloudfront/){: .tech}. Every push to the repository publishes the site through [GitHub Actions](https://github.com/features/actions){: .tech}, without a single stored access key (§8). The cost is the domain registration and half a dollar a month for DNS; the rest fits in the free allowances.

## 1. What you end up with

| Part | Why | Whose |
| --- | --- | --- |
| The business's Gmail | Root of every account: AWS, the registrar and GitHub write to it | The business's |
| GitHub organization and a `website` repository | Site sources, history of edits, automatic publishing | The business's (you co-own it) |
| A separate AWS account in your AWS Organization | Hosting, DNS, certificate; you pay for now, later it is handed over whole | Yours first, then the business's |
| A domain in [Amazon Route 53](https://aws.amazon.com/route53/){: .tech} | The site's name and DNS | Registered to the business owner |
| A certificate from [AWS Certificate Manager](https://aws.amazon.com/certificate-manager/){: .tech} | HTTPS for the name with and without `www.` | Free |
| S3 + CloudFront + a router function | Storing and serving the pages, choosing the language | The site account |
| An OIDC role for GitHub Actions | Publishing without keys | The site account |
| CloudFront logs + a small [AWS Lambda](https://aws.amazon.com/lambda/){: .tech} function | The visit counter in the footer | The site account |

The main idea of the layout: everything that belongs to the business is in the business's name from day one (mailbox, domain, GitHub organization, a separate AWS account), and you only help. When the site is ready, handing it over means changing passwords and the payment card, not moving anything.

## 2. Mailbox and GitHub

1. **A Gmail for the business**, e.g. `company.name@gmail.com`. Recovery phone: the business owner's; backup address: theirs or their partner's. Gmail ignores dots in the name, so `companyname@gmail.com` and `company.name@gmail.com` are the same mailbox.
2. **A GitHub organization** (free plan) named like the domain. You create it from your account and later add the business owners as *Owners*.
3. **A `website` repository**, empty: no README, no license. Private or public is your call: with a public one the "sources on GitHub" link in the site's footer works for everyone, with a private one only for members.
4. **Access for Claude:** install Claude's GitHub App on this organization (*Install & Authorize* → all repositories, or only `website`). Without it Claude can see the organization but cannot write to it.

## 3. A separate AWS account

1. In your [AWS Organization](https://aws.amazon.com/organizations/){: .tech}, create a new account: *AWS Organizations → Add an AWS account*. Its root address is the business mailbox from §2. Bills come to you; later the account can leave the organization and be handed over whole.
2. You can reach the new account from your main one with the role `OrganizationAccountAccessRole` (*Switch role*), but an IAM user `admin` with a console password is handier. Keep this account's console in a separate incognito window so it never gets mixed up with your main one.
3. If you work with Claude, connect the AWS connector to this new account (not to your main one!). Then whatever Claude does stays inside the site account.

## 4. The domain

1. **Register in Route 53** (*Registered domains → Register domains*). Registrant: the business owner; email: the business mailbox from §2; privacy protection: on; auto-renew: on. ICANN sends the registrant an email to confirm the address: confirm it within 15 days or the domain gets suspended.
2. It is simplest to register right in the site account. If the domain was already bought in the main account (as happened to us), it can move to the site account only **60 days** after registration: AWS treats that as a transfer and refuses it earlier. No need to wait: create a *hosted zone* for the name in the site account, and in the domain's page in the main account (*Actions → Edit name servers*) enter its four name servers. From then on DNS lives in the site account; moving the domain itself is a formality for later.
3. Check that it switched: `dig NS name.com` (or https://dns.google/resolve?name=name.com&type=NS) should show the new servers.

## 5. The certificate

A certificate for CloudFront is always requested in **us-east-1** (N. Virginia), even if everything else is in Europe.

1. *Certificate Manager → Request → Public certificate*: two names, `name.com` and `www.name.com`, DNS validation.
2. Two CNAME records that ACM shows go into the zone from §4 (Claude adds them itself; the console has a *Create records in Route 53* button). A few minutes later the status is *Issued*. Never delete the validation records: they let the certificate renew itself.

Request the first certificate in a new account by hand in the console: that is when AWS creates a service encryption key, and this step fails through the connector.

## 6. Storage and delivery

1. **An S3 bucket** in the nearest region, fully private (*Block all public access*). Static website hosting stays off on the bucket: only CloudFront will read it.
2. **A new account may not be allowed to create CloudFront distributions**: the first attempt gets "Your account must be verified before you can add new CloudFront resources". The cure is a case with AWS Support (*Account and billing → Account → Other Account Issues*) quoting the error and saying in one sentence that the account hosts a small static site. An answer takes from a few hours to a day, so open the case as soon as the account exists.
3. **A CloudFront distribution**: origin is the bucket through *Origin Access Control* (OAC), viewer protocol redirect HTTP→HTTPS, cache policy *CachingOptimized*, price class *North America and Europe*, HTTP/2 and HTTP/3. The bucket policy gets one rule: `cloudfront.amazonaws.com` may read, and only with the `AWS:SourceArn` of this distribution.
4. **Names and certificate**: *General → Edit → Alternate domain names* (both names) and *Custom SSL certificate* (the one for both names). Through the connector CloudFront does not accept this certificate, so this is another step by hand. Do not tick *Legacy clients support*: that is $600 a month.
5. **DNS**: A and AAAA *alias* records in the zone for `name.com` and `www.name.com`, pointing at the distribution's `xxxx.cloudfront.net` (every CloudFront distribution shares the alias zone `Z2FDTNDATAQYW2`).

## 7. The router and the site itself

A small [CloudFront Function](https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/cloudfront-functions.html){: .tech} on the *viewer-request* event does three things: sends `www.` to the bare name (301), sends the root `/` to the visitor's language (302: first the `lang` cookie from a previous visit, then the browser's `Accept-Language` header, otherwise the default language), and turns `/en/` into `/en/index.html`, because S3 behind OAC cannot do that on its own.

The site has no framework, like this one:

- each language's texts are in `content/<lang>.json`, one key per phrase, every language with the same set of keys;
- `scripts/build.py` puts the texts into a template and writes `dist/<lang>/index.html` for each language, plus `sitemap.xml`, `robots.txt` and `build-site.json` (who built it and when);
- each language has its own pages with `<link rel="alternate" hreflang>`, so search engines show everyone their version;
- the switches in the header are language and look, as on this site: a look is a set of CSS variables on `<html data-skin>`, and a cookie remembers the choice;
- the footer has a link to the repository, the publishing time linked to its commit, and visits today, this week, this month and in total.

## 8. Publishing without keys: OIDC

Usually, to let GitHub upload files to AWS, people create an AWS user with a permanent key and put the key into GitHub secrets. A leaked key works until somebody revokes it. [OpenID Connect](https://openid.net/developers/how-connect-works/){: .tech} needs no key:

1. The site account registers the provider `token.actions.githubusercontent.com` once (audience `sts.amazonaws.com`).
2. A role is created that can be used only with a GitHub token (a pass) for **this repository and the `main` branch**. Its rights: write files to the site bucket and invalidate the distribution's cache, nothing else.
3. The workflow asks for the pass (`permissions: id-token: write`), trades it for the role's temporary rights for an hour (`aws-actions/configure-aws-credentials`), runs `aws s3 sync dist s3://bucket --delete` and `aws cloudfront create-invalidation --paths "/*"`.

One catch that many guides do not mention yet: GitHub now writes the token's `sub` field not as `repo:org/repo:ref:refs/heads/main` but with numeric ids, `repo:org@123456/repo@7890123:ref:refs/heads/main`. If the role expects the old form, AWS answers "Not authorized to perform sts:AssumeRoleWithWebIdentity". The easiest way to learn your exact `sub` is to print it from the token in one workflow step (without the token itself) and put exactly that into the role.

## 9. The visit counter

It works like [this site's counter](visit-counter.md), except that it counts the whole site: CloudFront writes logs (without IP addresses) to a separate private bucket, once an hour a Lambda function recounts page openings (answers 200 and 304, no robots) and puts a tiny `stats.json` next to the pages: today, 7 days, 30 days, total. The footer reads it. The publishing role cannot touch that file (an explicit *Deny*), and `aws s3 sync` skips it (`--exclude stats.json`).

## 10. Search engines

1. [Google Search Console](https://search.google.com/search-console){: .tech} → *Domain property* → a `google-site-verification=…` TXT record in the zone → *Verify*. Never delete that record.
2. *Sitemaps* → the full address `https://name.com/sitemap.xml`. Optionally *URL inspection → Request indexing* for each language version.
3. [Bing Webmaster Tools](https://www.bing.com/webmasters){: .tech}: import from Search Console with one button (which also covers DuckDuckGo and others that use Bing's results).
4. For a local business the most important one is a [Google Business Profile](https://www.google.com/business/){: .tech} on the owner's account: a card on Maps, phone, photos of the work, reviews.

All of it is free. A new site usually shows up in results within days; high up for competitive searches, within months, and reviews and fresh photos of the work help most.

## 11. If the domain is different

- **Generic domains such as .com, .net, .org**: everything as above. The 60-day rule for moving between accounts applies to them too.
- **Country domains (.es, .ua, .de, …)**: first check Route 53's list to see whether it sells that zone and what it requires of the owner (sometimes a local address or document). If it does not, register with a local registrar and enter your Route 53 zone's four name servers there. Everything from §5 on stays the same.
- **Contacts in Spain**: Route 53 requires a province code; for the Balearic Islands it is `PM`.
- **A subdomain of an existing site** (`shop.name.com`): no registration needed; delegate the subdomain (NS records in the parent zone) or add the records right in the parent zone; the certificate is for the subdomain.
- **The domain is still somewhere else** (a previous contractor, another registrar): a transfer to Route 53 needs an authorization code and the old registrar's lock removed; if you want it faster, leave the domain there and change only the name servers.

## 12. Who does what

| A person in a console | Claude with commands |
| --- | --- |
| Gmail, GitHub organization, installing Claude's GitHub App | The repository: site, texts in every language, build, workflow |
| New AWS account, the `admin` user, the AWS connector | The Route 53 zone and every DNS record |
| Registering the domain and confirming the ICANN email | The bucket, its policy, OAC, the router function |
| The first ACM certificate | Further certificates and their validation records |
| The Support case about CloudFront verification | The CloudFront distribution |
| Names and certificate on the distribution | The OIDC role, the counter, site updates |
| Google Search Console (verification), Business Profile | Google's TXT record, the sitemap, edits of texts and photos |

The left column holds the steps the AWS connector cannot do (or that the owner should do anyway). Everything else is one sentence in a chat.

## References

1. Amazon CloudFront Developer Guide. *Restrict access to an Amazon S3 origin (origin access control).* https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/private-content-restricting-access-to-s3.html
2. Amazon CloudFront Developer Guide. *Use alternate domain names and HTTPS.* https://docs.aws.amazon.com/AmazonCloudFront/latest/DeveloperGuide/using-https-alternate-domain-names.html
3. Amazon Route 53 Developer Guide. *Transferring a domain to a different AWS account.* https://docs.aws.amazon.com/Route53/latest/DeveloperGuide/domain-transfer-between-aws-accounts.html
4. GitHub Docs. *Configuring OpenID Connect in Amazon Web Services.* https://docs.github.com/en/actions/security-for-github-actions/security-hardening-your-deployments/configuring-openid-connect-in-amazon-web-services
5. Google Search Central. *Get started with Search Console.* https://support.google.com/webmasters/answer/9128668
6. This site: [Who is reading this? Counting visits without a tracker](visit-counter.md) and [the site's sources](https://github.com/krm-demo/krm-demo-org-site).
