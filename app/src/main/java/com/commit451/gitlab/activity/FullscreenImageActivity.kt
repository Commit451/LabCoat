package com.commit451.gitlab.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import coil.api.load
import com.commit451.gitlab.App
import com.commit451.gitlab.R
import com.commit451.gitlab.model.api.Project
import com.github.chrisbanes.photoview.PhotoView
import com.google.android.material.appbar.MaterialToolbar

/**
 * A full-screen activity that opens the clicked images
 */
class FullscreenImageActivity : BaseActivity() {

    companion object {

        private const val KEY_URL = "url"
        private const val KEY_PROJECT = "project"

        fun newIntent(context: Context, project: Project, url: String): Intent {
            val intent = Intent(context, FullscreenImageActivity::class.java)
            intent.putExtra(KEY_PROJECT, project)
            intent.putExtra(KEY_URL, url)
            return intent
        }
    }

    private val photoView: PhotoView
        get() = requireNotNull(findViewById<PhotoView>(R.id.photoView))

    private val toolbar: MaterialToolbar
        get() = requireNotNull(findViewById<MaterialToolbar>(R.id.toolbar))

    private lateinit var project: Project

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fullscreen_image)

        project = intent.getParcelableExtra(KEY_PROJECT)!!

        toolbar.setNavigationIcon(R.drawable.ic_back_24dp)
        toolbar.setNavigationOnClickListener {
            onBackPressed()
        }

        photoView.scaleType = ImageView.ScaleType.FIT_CENTER

        var imageUrl: String = intent.getStringExtra(KEY_URL)!!
        if (imageUrl.startsWith("/")) {
            imageUrl = App.get().getAccount().serverUrl.toString() + project.pathWithNamespace + imageUrl
        }
        photoView.load(imageUrl)
    }
}
