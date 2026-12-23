package com.junkfood.seal.ui.page.settings.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.junkfood.seal.App.Companion.context
import com.junkfood.seal.Downloader
import com.junkfood.seal.database.objects.CookieProfile
import com.junkfood.seal.util.COOKIES
import com.junkfood.seal.util.DatabaseUtil
import com.junkfood.seal.util.DownloadUtil
import com.junkfood.seal.util.DownloadUtil.toCookiesFileContent
import com.junkfood.seal.util.FileUtil
import com.junkfood.seal.util.FileUtil.getCookiesFile
import com.junkfood.seal.util.PreferenceUtil.updateBoolean
import com.junkfood.seal.util.isLoggedIn
import com.junkfood.seal.util.loginDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CookiesViewModel : ViewModel() {
    companion object {
        const val NEW_PROFILE_ID = 0
    }

    data class ViewState(
        val showEditDialog: Boolean = false,
        val showDeleteDialog: Boolean = false,
        val editingCookieProfile: CookieProfile = CookieProfile(
            id = NEW_PROFILE_ID,
            url = "",
            content = ""
        )
    )

    val cookiesFlow = DatabaseUtil.getCookiesFlow()

    private val mutableStateFlow = MutableStateFlow(ViewState())
    val stateFlow = mutableStateFlow.asStateFlow()

    private var linkBehindLogin: String? = null

    /** Shows the site of a link that could not be downloaded without an account */
    fun startLogin(link: String) {
        linkBehindLogin = link
        updateUrl("https://${loginDomain(link)}")
    }

    /** The browser page was closed: with an account signed in, use it and download the link again */
    fun finishLogin() {
        val link = linkBehindLogin ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val cookies = DownloadUtil.getCookieListFromDatabase().getOrNull() ?: return@launch
            val domain = loginDomain(link)
            if (!isLoggedIn(domain, cookies.map { it.domain to it.name })) return@launch
            linkBehindLogin = null
            FileUtil.writeContentToFile(cookies.toCookiesFileContent(), context.getCookiesFile())
            val site = "https://$domain"
            if (cookiesFlow.first().none { it.url == site }) DatabaseUtil.insertCookieProfile(
                CookieProfile(id = NEW_PROFILE_ID, url = site, content = "")
            )
            COOKIES.updateBoolean(true)
            Downloader.quickDownload(link)
        }
    }

    fun showEditCookieDialog(
        cookieProfile: CookieProfile = CookieProfile(
            id = NEW_PROFILE_ID,
            url = "https://",
            content = ""
        )
    ) {
        mutableStateFlow.update {
            it.copy(
                editingCookieProfile = cookieProfile,
                showEditDialog = true
            )
        }
    }

    fun showDeleteCookieDialog(cookieProfile: CookieProfile) {
        mutableStateFlow.update {
            it.copy(
                editingCookieProfile = cookieProfile,
                showDeleteDialog = true
            )
        }
    }

    fun deleteCookieProfile(cookieProfile: CookieProfile = stateFlow.value.editingCookieProfile) {
        viewModelScope.launch(Dispatchers.IO) { DatabaseUtil.deleteCookieProfile(cookieProfile) }
    }

    fun generateNewCookies(content: String) {
        viewModelScope.launch(Dispatchers.IO) {
            mutableStateFlow.update {
                val newProfile = it.editingCookieProfile.copy(content = content)
                DatabaseUtil.updateCookieProfile(newProfile)
                it.copy(editingCookieProfile = newProfile)
            }
        }
    }

    fun updateUrl(url: String) =
        mutableStateFlow.update { it.copy(editingCookieProfile = it.editingCookieProfile.copy(url = url)) }

    fun updateContent(content: String) =
        mutableStateFlow.update {
            it.copy(
                editingCookieProfile = it.editingCookieProfile.copy(
                    content = content
                )
            )
        }

    fun updateCookieProfile() {
        viewModelScope.launch(Dispatchers.IO) {
            mutableStateFlow.update {
                if (it.editingCookieProfile.id == NEW_PROFILE_ID) {
                    DatabaseUtil.insertCookieProfile(it.editingCookieProfile)
                } else {
                    DatabaseUtil.updateCookieProfile(it.editingCookieProfile)
                }
                it.copy(showEditDialog = false)
            }
        }
    }

    fun hideDialog() {
        mutableStateFlow.update {
            it.copy(
                showEditDialog = false,
                showDeleteDialog = false
            )
        }
    }

}