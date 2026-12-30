package com.matijasokol.repo.domain

import com.matijasokol.repo.domain.model.Repo

interface RepoCache {

    suspend fun insertRepo(repo: Repo)

    suspend fun insertRepos(repos: List<Repo>)

    suspend fun getRepo(repoId: Long): Repo

    suspend fun getAllRepos(): List<Repo>

    suspend fun deleteAll()

    suspend fun replaceRepos(repos: List<Repo>)

    suspend fun updateFollowersCount(count: Int, authorId: Long)

    suspend fun updateReposCount(count: Int, authorId: Long)
}
