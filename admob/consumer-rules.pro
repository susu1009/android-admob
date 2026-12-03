# Google Mobile Ads / UMP ship their own consumer rules.
# :mediation-* modules are found by class name from manifest meta-data (AdMediation.discover).
-keep class * implements com.banv.admob.MediationNetwork { public <init>(); }
