package sumdu.edu.ua.travel.service;

/** Які плани показувати у списку. */
public enum PlanScope {
    /** Усі доступні користувачу: публічні + власні (адміністратору — усі). */
    VISIBLE,
    /** Лише публічні плани. */
    PUBLIC,
    /** Лише власні плани. */
    MINE
}
