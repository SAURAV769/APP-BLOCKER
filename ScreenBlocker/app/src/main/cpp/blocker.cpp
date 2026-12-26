#include <jni.h>
#include <string>
#include <vector>
#include <algorithm>
#include <cctype>

static std::string toLower(std::string s) {
    std::transform(s.begin(), s.end(), s.begin(),
                   [](unsigned char c) { return std::tolower(c); });
    return s;
}

static std::string jstr(JNIEnv *env, jstring js) {
    if (!js) return "";
    const char *c = env->GetStringUTFChars(js, nullptr);
    std::string s(c);
    env->ReleaseStringUTFChars(js, c);
    return s;
}

static std::vector<std::string> jarr(JNIEnv *env, jobjectArray arr) {
    std::vector<std::string> out;
    if (!arr) return out;
    jsize n = env->GetArrayLength(arr);
    for (jsize i = 0; i < n; i++) {
        auto js = (jstring) env->GetObjectArrayElement(arr, i);
        out.push_back(toLower(jstr(env, js)));
        env->DeleteLocalRef(js);
    }
    return out;
}

// true => ye app/website block honi chahiye
extern "C" JNIEXPORT jboolean JNICALL
Java_com_example_screenblocker_NativeBridge_shouldBlock(
        JNIEnv *env, jclass /*clazz*/,
        jstring pkg, jstring url,
        jobjectArray blockedApps, jobjectArray blockedSites) {

    std::string p = toLower(jstr(env, pkg));
    std::string u = toLower(jstr(env, url));

    for (const auto &a : jarr(env, blockedApps))
        if (!a.empty() && p == a) return JNI_TRUE;

    if (!u.empty())
        for (const auto &s : jarr(env, blockedSites))
            if (!s.empty() && u.find(s) != std::string::npos) return JNI_TRUE;

    return JNI_FALSE;
}
