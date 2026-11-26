package com.hammad.data.repositories

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.ktx.auth
import com.google.firebase.auth.ktx.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await
import com.hammad.domain.repositories.AuthRepositoryContract

class AuthRepository : AuthRepositoryContract {

    private val auth = FirebaseAuth.getInstance()
    private val db = Firebase.firestore   // Better way

    override suspend fun login(email: String, password: String): Result<FirebaseUser> {
        return try {
            val result = auth.signInWithEmailAndPassword(email, password).await()
            Result.success(result.user!!)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun Signup(email: String, password: String, name: String): Result<FirebaseUser> {
        return try {

            // 1) Create Account
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val user = result.user!!

            // 2) Update Auth Display Name
            val profileUpdates = userProfileChangeRequest {
                displayName = name
            }
            user.updateProfile(profileUpdates).await()

            // 3) Save user data to Firestore
            val userData = hashMapOf(
                "uid" to user.uid,
                "name" to name,
                "email" to email
            )

            db.collection("users")
                .document(user.uid)
                .set(userData)
                .await()

            Result.success(user)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetPassword(email: String): Result<Boolean> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    override fun logout(): Result<Boolean> {
        return try {
            auth.signOut()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
