using UnityEditor;
using UnityEditor.SceneManagement;
using UnityEngine.SceneManagement;

static class IceStartup
{
    [InitializeOnLoadMethod]
    static void Initialize()
    {
        EditorApplication.delayCall += () =>
        {
            if (EditorApplication.isPlayingOrWillChangePlaymode ||
                SessionState.GetBool("IceMelt.Opened", false)) return;
            SessionState.SetBool("IceMelt.Opened", true);
            var current = SceneManager.GetActiveScene();
            if (SceneManager.sceneCount == 1 && current.isLoaded &&
                !current.isDirty && string.IsNullOrEmpty(current.path))
                EditorSceneManager.OpenScene("Assets/Scenes/IceMelt.unity");
        };
    }
}

