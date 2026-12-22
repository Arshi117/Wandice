package app.wandice.core

/** What a user asks for. 全部 is any of them. */
enum class Category { EAT, PLAY }

/**
 * The kinds of place we show, by OpenStreetMap's own word for them (the tiles' `subclass`), with the
 * introduction a card shows when a place has none of its own (P-03).
 *
 * Left out on purpose:
 * - places of worship (D-15);
 * - artwork: mostly single statues (WD-30);
 * - castle: in cities mostly palaces and mansions nobody can enter;
 * - playground, sports_centre, library: open to all, but not where friends go for an outing.
 */
enum class Kind(
    val osm: String,
    val category: Category,
    val introduction: String,
) {
    RESTAURANT("restaurant", Category.EAT, "一家餐厅"),
    CAFE("cafe", Category.EAT, "一家咖啡馆"),
    FAST_FOOD("fast_food", Category.EAT, "一家快餐店"),
    FOOD_COURT("food_court", Category.EAT, "一处美食广场"),
    BAR("bar", Category.EAT, "一家酒吧"),
    PUB("pub", Category.EAT, "一家酒馆"),
    BEER_GARDEN("biergarten", Category.EAT, "一处啤酒花园"),
    BAKERY("bakery", Category.EAT, "一家面包店"),
    ICE_CREAM("ice_cream", Category.EAT, "一家冰淇淋店"),

    ATTRACTION("attraction", Category.PLAY, "一处景点"),
    VIEWPOINT("viewpoint", Category.PLAY, "一处观景点"),
    MUSEUM("museum", Category.PLAY, "一座博物馆"),
    GALLERY("gallery", Category.PLAY, "一家美术馆"),
    ARTS_CENTRE("arts_centre", Category.PLAY, "一座艺术中心"),
    PARK("park", Category.PLAY, "一座公园"),
    GARDEN("garden", Category.PLAY, "一座花园"),
    ZOO("zoo", Category.PLAY, "一座动物园"),
    AQUARIUM("aquarium", Category.PLAY, "一座水族馆"),
    THEME_PARK("theme_park", Category.PLAY, "一座主题乐园"),
    WATER_PARK("water_park", Category.PLAY, "一座水上乐园"),
    THEATRE("theatre", Category.PLAY, "一座剧院"),
    CINEMA("cinema", Category.PLAY, "一家电影院"),
    BOWLING("bowling_alley", Category.PLAY, "一家保龄球馆"),
    ARCADE("amusement_arcade", Category.PLAY, "一家游戏厅"),
    ESCAPE_GAME("escape_game", Category.PLAY, "一家密室逃脱"),
    MINI_GOLF("miniature_golf", Category.PLAY, "一处迷你高尔夫"),
    ICE_RINK("ice_rink", Category.PLAY, "一座溜冰场"),
    ;

    companion object {
        private val byOsm = entries.associateBy { it.osm }

        fun of(osm: String?): Kind? = byOsm[osm]
    }
}

/** A real place, the same whichever source it came from (A-09). */
data class Place(
    val id: String,
    /** As written where the place is. */
    val name: String,
    /** The source's own Chinese name, when it adds something to [name]; never a translation of ours (A-06). */
    val chineseName: String?,
    val kind: Kind,
    val location: GeoPoint,
)
