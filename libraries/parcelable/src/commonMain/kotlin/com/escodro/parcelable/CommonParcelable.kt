package com.escodro.parcelable

/**
 * Interface to be implemented by the classes that are going to be parcelable and serializable
 * in KMP.
 *
 * This interface inherits from [CommonSerializable] to ensure that any parcelable class
 * can also be handled by state-saving mechanisms that rely on Java Serialization (e.g.
 * when stored in a collection in Compose's rememberSaveable).
 */
expect interface CommonParcelable : CommonSerializable
