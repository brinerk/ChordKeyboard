package com.example.chordkeyboard

/** Side-relative gestures. INNER = toward screen centre, OUTER = toward screen edge. */
enum class G { TAP, UP, DOWN, INNER, OUTER }

object Layouts {
    private val T = G.TAP; private val U = G.UP; private val D = G.DOWN
    private val I = G.INNER; private val O = G.OUTER
    private val N: G? = null

    // key = (left thumb gesture, right thumb gesture); null = that thumb not used
    val letters = mapOf<Pair<G?, G?>, String>(
        // single thumb (10)
        Pair(T, N) to " ", Pair(U, N) to "a", Pair(D, N) to "o", Pair(I, N) to "i", Pair(O, N) to "⌫",
        Pair(N, T) to "e", Pair(N, U) to "t", Pair(N, D) to "n", Pair(N, I) to "s", Pair(N, O) to "h",
        // left tap held + right flick (4)
        Pair(T, U) to "r", Pair(T, D) to "d", Pair(T, I) to "l", Pair(T, O) to "w",
        // right tap held + left flick (4)
        Pair(U, T) to "c", Pair(D, T) to "u", Pair(I, T) to "m", Pair(O, T) to "f",
        // both tap
        Pair(T, T) to "⏎",
        // simultaneous flicks (16)
        Pair(U, U) to "g", Pair(D, D) to "y", Pair(O, I) to "p", Pair(I, O) to "b",
        Pair(I, I) to "v", Pair(O, O) to "k", Pair(U, D) to "j", Pair(D, U) to "x",
        Pair(U, I) to "q", Pair(D, I) to "z", Pair(I, U) to ".", Pair(I, D) to ",",
        Pair(O, U) to "'", Pair(O, D) to "?", Pair(U, O) to "⇧", Pair(D, O) to "123",
    )

    val symbols = mapOf<Pair<G?, G?>, String>(
        Pair(T, N) to " ", Pair(U, N) to "1", Pair(D, N) to "2", Pair(I, N) to "3", Pair(O, N) to "⌫",
        Pair(N, T) to "0", Pair(N, U) to "4", Pair(N, D) to "5", Pair(N, I) to "6", Pair(N, O) to "7",
        Pair(T, U) to "8", Pair(T, D) to "9", Pair(T, I) to "-", Pair(T, O) to "+",
        Pair(U, T) to "(", Pair(D, T) to ")", Pair(I, T) to "/", Pair(O, T) to "*",
        Pair(T, T) to "⏎",
        Pair(U, U) to "@", Pair(D, D) to "&", Pair(O, I) to ":", Pair(I, O) to "?",
        Pair(I, I) to "!", Pair(O, O) to ";", Pair(U, D) to "#", Pair(D, U) to "%",
        Pair(U, I) to "$", Pair(D, I) to "=", Pair(I, U) to ".", Pair(I, D) to ",",
        Pair(O, U) to "'", Pair(O, D) to "\"", Pair(U, O) to "_", Pair(D, O) to "ABC",
    )

    /**
     * Layout 1 "Easy motions": the 8 two-thumb flicks that run along the same axis
     * (parallel: both up / both down / both left / both right; contrary: converge / diverge /
     * one up one down) carry the 8 most frequent letters after E. Space and E sit on the thumb taps.
     */
    val easy = mapOf<Pair<G?, G?>, String>(
        // taps
        Pair(T, N) to " ", Pair(N, T) to "e", Pair(T, T) to "⌫",
        // same-axis simultaneous flicks: the most frequent letters
        Pair(I, I) to "t",  // converge
        Pair(U, U) to "a",  // both up
        Pair(D, D) to "o",  // both down
        Pair(O, I) to "i",  // both left
        Pair(I, O) to "n",  // both right
        Pair(U, D) to "s",  // left up, right down
        Pair(D, U) to "h",  // left down, right up
        Pair(O, O) to "r",  // diverge
        // single-thumb flicks
        Pair(U, N) to "d", Pair(D, N) to "l", Pair(I, N) to "u", Pair(O, N) to ".",
        Pair(N, U) to "c", Pair(N, D) to "m", Pair(N, I) to "w", Pair(N, O) to ",",
        // left tap held + right flick
        Pair(T, U) to "f", Pair(T, D) to "g", Pair(T, I) to "y", Pair(T, O) to "p",
        // right tap held + left flick
        Pair(U, T) to "b", Pair(D, T) to "v", Pair(I, T) to "k", Pair(O, T) to "⏎",
        // perpendicular simultaneous flicks
        Pair(U, I) to "j", Pair(D, I) to "x", Pair(U, O) to "q", Pair(D, O) to "z",
        Pair(I, U) to "⇧", Pair(I, D) to "'", Pair(O, U) to "123", Pair(O, D) to "?",
    )

    val easySymbols = symbols + mapOf<Pair<G?, G?>, String>(
        Pair(T, T) to "⌫", Pair(O, T) to "⏎", Pair(O, N) to "*",
        Pair(O, U) to "ABC", Pair(D, O) to "'",
    )

    const val COUNT = 2
    val names = listOf("Classic (single-thumb first)", "Easy motions (same-axis flicks on top letters)")

    fun lookup(id: Int, l: G?, r: G?, sym: Boolean): String? {
        val m = if (id == 1) (if (sym) easySymbols else easy) else (if (sym) symbols else letters)
        return m[Pair(l, r)]
    }
}

object Words {
    val list = ("the be to of and a in that have it for not on with he as you do at this but his by from they we say her she or an will my one all would there their what so up out if about who get which go me when make can like time no just him know take people into year your good some could them see other than then now look only come its over think also back after use two how our work first well way even new want because any these give day most us is was are were been has had did said each tell does set three want air play small end put home read hand port large spell add even land here must big high such follow act why ask men change went light kind off need house picture try again animal point mother world near build self earth father head stand own page should country found answer school grow study still learn plant cover food sun four between state keep eye never last let thought city tree cross farm hard start might story saw far sea draw left late run while press close night real life few north open seem together next white children begin got walk example ease paper group always music those both mark often letter until mile river car feet care second book carry took science eat room friend began idea fish mountain stop once base hear horse cut sure watch color face wood main enough plain girl usual young ready above ever red list though feel talk bird soon body dog family direct pose leave song measure door product black short numeral class wind question happen complete ship area half rock order fire south problem piece told knew pass since top whole king space heard best hour better true during hundred five remember step early hold west ground interest reach fast verb sing listen six table travel less morning ten simple several vowel toward war lay against pattern slow center love person money serve appear road map rain rule govern pull cold notice voice unit power town fine certain fly fall lead cry dark machine note wait plan figure star box noun field rest correct able pound done beauty drive stood contain front teach week final gave green oh quick develop ocean warm free minute strong special mind behind clear tail produce fact street inch multiply nothing course stay wheel full force blue object decide surface deep moon island foot system busy test record boat common gold possible plane stead dry wonder laugh thousand ago ran check game shape equate hot miss brought heat snow tire bring yes distant fill east paint language among hello thanks please sorry today tomorrow tonight message phone").split(" ").distinct()
}
