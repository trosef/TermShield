<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:ts="http://termshield.example.com/ns/insurance"
                exclude-result-prefixes="ts">
    <xsl:output method="html" encoding="UTF-8" indent="yes"/>
    <xsl:param name="filterMode" select="'all'"/>
    <xsl:param name="quoteUrl" select="'quote'"/>
    <xsl:param name="allUrl" select="'my-quotes'"/>
    <xsl:param name="filterUrl" select="'my-quotes?filterMode=tobacco-filter'"/>
    <!-- Cross-document lookup of the stable rate ID saved on each quote. -->
    <xsl:variable name="rates" select="document('rates.xml')/ts:rates"/>

    <xsl:template match="/">
        <html lang="en"><head>
            <meta charset="UTF-8"/>
            <meta name="viewport" content="width=device-width, initial-scale=1"/>
            <title>My Quotes | TermShield</title>
            <style>
                body { margin:0; background:#f4f7fb; color:#19324a; font:16px Arial,sans-serif; }
                header { background:#0a3858; color:#fff; padding:1rem max(5vw,1.25rem); display:flex; justify-content:space-between; gap:1rem; align-items:center; }
                header a { color:#d9f3ff; } main { padding:2rem max(5vw,1.25rem); }
                .switch a { display:inline-block; padding:.55rem .8rem; border:1px solid #96b4c9; border-radius:99px; color:#0a3858; background:#fff; text-decoration:none; margin-right:.4rem; }
                .quotes { display:grid; grid-template-columns:repeat(auto-fit,minmax(255px,1fr)); gap:1rem; margin-top:1.5rem; }
                .quote { background:#fff; border:1px solid #d5e1ea; border-radius:12px; padding:1.1rem; box-shadow:0 3px 12px #163a5014; }
                .quote h3 { margin:.1rem 0 .8rem; } .money { color:#007f66; font-weight:bold; font-size:1.45rem; }
                .bar-track { background:#e5eef4; border-radius:99px; height:12px; overflow:hidden; margin:.35rem 0 1rem; }
                .bar { height:100%; background:linear-gradient(90deg,#00a67f,#62c7a9); border-radius:99px; }
                .meta { color:#526d80; font-size:.91rem; } .actions a { color:#076a9a; font-weight:bold; margin-right:.85rem; }
                .group-title { margin:1.8rem 0 -.7rem; } .empty { background:#fff; padding:1rem; border-radius:10px; }
            </style>
        </head><body>
            <header><strong>TermShield</strong><a href="{$quoteUrl}">Calculator</a></header>
            <main>
                <h1>My saved quotes</h1>
                <p>Compare saved scenarios by monthly premium. Each base rate is read from the current actuarial XML table.</p>
                <nav class="switch"><a href="{$allUrl}">All quotes</a><a href="{$filterUrl}">Group by tobacco use</a></nav>
                <xsl:choose>
                    <xsl:when test="$filterMode = 'tobacco-filter'"><xsl:apply-templates select="ts:quotes" mode="filter-tobacco"/></xsl:when>
                    <xsl:otherwise><xsl:apply-templates select="ts:quotes" mode="all"/></xsl:otherwise>
                </xsl:choose>
            </main>
        </body></html>
    </xsl:template>

    <xsl:template match="ts:quotes" mode="all">
        <xsl:choose>
            <xsl:when test="ts:quote"><section class="quotes">
                <xsl:for-each select="ts:quote">
                    <xsl:sort select="ts:monthlyPremium" data-type="number" order="ascending"/>
                    <xsl:call-template name="quote-card"/>
                </xsl:for-each>
            </section></xsl:when>
            <xsl:otherwise><p class="empty">No quotes yet. Return to the calculator to save your first scenario.</p></xsl:otherwise>
        </xsl:choose>
    </xsl:template>

    <xsl:template match="ts:quotes" mode="filter-tobacco">
        <h2 class="group-title">Non-smoker quotes</h2><section class="quotes">
            <xsl:for-each select="ts:quote[ts:tobaccoUse = 'non-smoker']">
                <xsl:sort select="ts:monthlyPremium" data-type="number" order="ascending"/>
                <xsl:call-template name="quote-card"/>
            </xsl:for-each>
        </section>
        <h2 class="group-title">Smoker quotes</h2><section class="quotes">
            <xsl:for-each select="ts:quote[ts:tobaccoUse = 'smoker']">
                <xsl:sort select="ts:monthlyPremium" data-type="number" order="ascending"/>
                <xsl:call-template name="quote-card"/>
            </xsl:for-each>
        </section>
    </xsl:template>

    <xsl:template name="quote-card">
        <xsl:variable name="rateId" select="@rateRef"/>
        <xsl:variable name="rate" select="$rates/ts:rate[@id = $rateId]/@baseRate"/>
        <article class="quote">
            <h3><xsl:value-of select="@id"/> · <xsl:value-of select="ts:termYears"/>-year term</h3>
            <div class="money"><xsl:value-of select="format-number(ts:monthlyPremium, '$#,##0.00')"/> / month</div>
            <div class="bar-track"><div class="bar" style="width:{format-number(ts:monthlyPremium div 25000 * 100, '0')}%;"/></div>
            <p><strong>Coverage:</strong> <xsl:value-of select="format-number(ts:coverageAmount, '$#,##0.00')"/><br/>
               <strong>Term total:</strong> <xsl:value-of select="format-number(ts:totalTermCost, '$#,##0.00')"/></p>
            <p class="meta"><xsl:value-of select="ts:age"/> years · <xsl:value-of select="ts:gender"/> · <xsl:value-of select="ts:tobaccoUse"/><br/>
               Rate <xsl:value-of select="@rateRef"/>: <xsl:value-of select="$rate"/> per $1,000</p>
            <p class="actions"><a href="{$quoteUrl}?id={@id}">View</a><a href="{$quoteUrl}?action=edit&amp;id={@id}">Edit</a><a href="{$quoteUrl}?action=delete&amp;id={@id}" onclick="return confirm('Delete this quote?');">Delete</a></p>
        </article>
    </xsl:template>
</xsl:stylesheet>
